package ro.toolvault.quoting;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import ro.toolvault.quoting.OtherServices.Problem;
import ro.toolvault.testing.ServiceTest;

/** Runs the whole service with a real database. WorkCalculatorTest covers the calculation. */
class QuotesTest extends ServiceTest {

  private static final OtherServices SERVICES = new OtherServices();
  private static final String CABLING = "/api/catalogue/job-types/cabling";
  private static final String CLIENT = "/api/interventions/clients/" + OtherServices.CLIENT;

  /** 3 openings in BCA and 2 + 3.5 m of cable: 75.00 + 47.03 RON. */
  private static final String WORK =
      """
      "jobType": "cabling",
      "answers": {"workKind": "new", "wallType": "bca", "openings": 3, "sockets": 0,
                  "cableLength": 3.5}
      """;

  private static final String QUOTE =
      "{\"clientId\": \"%s\", %s}".formatted(OtherServices.CLIENT, WORK);
  private static final String CONCRETE_QUOTE =
      QUOTE.replace("\"bca\"", "\"concrete\", \"rebar\": \"no\"");
  private static final String ADDITION = "{" + WORK.replace("3.5", "0") + "}";

  QuotesTest() {
    super("/api/quoting");
  }

  @DynamicPropertySource
  static void addresses(DynamicPropertyRegistry registry) {
    for (String service : List.of("catalogue", "interventions", "inventory")) {
      registry.add("tool-vault.services." + service, SERVICES::address);
    }
  }

  @BeforeEach
  void reset() {
    SERVICES.reset();
  }

  @Test
  void createsADraft() throws Exception {
    var created = post("/quotes", QUOTE);
    assertThat(created).hasStatus(201);
    assertThat(created).bodyJson().isLenientlyEqualTo(
        """
        {"status": "draft", "acceptedAt": null, "projectId": null,
         "client": {"name": "Ștefan Pop", "phone": "0700 000 000", "address": "Str. Exemplu 1"},
         "work": {
           "jobType": {"code": "cabling", "name": {"ro": "Cablare", "en": "Cabling"}},
           "answers": {"workKind": "new", "wallType": "bca", "openings": "3", "sockets": "0",
                       "cableLength": "3.5"},
           "operations": [
             {"code": "layCable", "name": {"ro": "Pozare cablu", "en": "Laying cable"},
              "unit": "metre", "price": 8.55, "quantity": 5.5, "total": 47.03},
             {"code": "drillBca", "unit": "piece", "price": 25, "quantity": 3, "total": 75}],
           "total": 122.03,
           "materials": [{"code": "cable", "unit": "metre", "quantity": 6.05},
                         {"code": "clip", "unit": "piece", "quantity": 2}]}}
        """);
    assertThat(created).bodyText().contains("\"total\":122.03", "\"price\":25.00");

    // The database returns exactly the same
    assertThat(workOf(get("/quotes/" + idOf(created)))).isEqualTo(workOf(created));
    assertThat(get("/quotes")).bodyJson().extractingPath("$[0]").asMap()
        .containsEntry("id", idOf(created))
        .containsEntry("status", "draft")
        .containsEntry("clientName", "Ștefan Pop")
        .containsEntry("total", 122.03);
  }

  @Test
  void asksTheOtherServicesAsTheSameUser() {
    String token = token("another-owner");
    assertThat(send(HttpMethod.POST, "/quotes", QUOTE, token)).hasStatus(201);
    assertThat(SERVICES.tokens).containsExactly("Bearer " + token);
  }

  @Test
  void theDocumentLanguageStartsAsThePreferenceOfTheClient() {
    assertThat(post("/quotes", QUOTE)).bodyJson()
        .extractingPath("$.documentLanguage").isEqualTo("en");
    String chosen = QUOTE.replace("{\"clientId\"", "{\"documentLanguage\": \"ro\", \"clientId\"");
    assertThat(post("/quotes", chosen)).bodyJson()
        .extractingPath("$.documentLanguage").isEqualTo("ro");
  }

  @Test
  void showsTheCurrentAvailabilityOfEachTool() throws Exception {
    var bca = post("/quotes", QUOTE);
    assertThat(availability(bca, "hammerDrill")).isEqualTo("available"); // One of two is
    assertThat(availability(bca, "vacuum")).isEqualTo("missing");
    var concrete = post("/quotes", CONCRETE_QUOTE);
    assertThat(availability(concrete, "rotaryHammer")).isEqualTo("inMaintenance");

    SERVICES.replace("/api/inventory/tools", "inMaintenance", "available");
    assertThat(availability(get("/quotes/" + idOf(concrete)), "rotaryHammer"))
        .isEqualTo("available");
  }

  @Test
  void editsADraft() throws Exception {
    String path = "/quotes/" + idOf(post("/quotes", QUOTE));
    var edited = put(path, CONCRETE_QUOTE);
    assertThat(edited).hasStatusOk();
    assertThat(edited).bodyJson().extractingPath("$.work.total").isEqualTo(227.03);
    assertThat(workOf(get(path))).isEqualTo(workOf(edited)).contains("drillConcrete");
  }

  @Test
  void acceptingCreatesAProject() throws Exception {
    String quoteId = idOf(post("/quotes", QUOTE));
    var accepted = post("/quotes/" + quoteId + "/accept", null);
    assertThat(accepted).hasStatus(201);
    assertThat(accepted).bodyJson().isLenientlyEqualTo(
        """
        {"quote": {"id": "%s", "status": "accepted", "projectId": "%s"}, "additions": [],
         "total": 122.03}
        """
            .formatted(quoteId, idOf(accepted)));
    assertThat(get("/quotes/" + quoteId)).bodyJson()
        .extractingPath("$.projectId").isEqualTo(idOf(accepted));
    assertThat(get("/projects")).bodyJson().extractingPath("$[0]").asMap()
        .containsEntry("id", idOf(accepted))
        .containsEntry("additions", 0);
  }

  @Test
  void anAcceptedQuoteCannotBeChanged() throws Exception {
    String path = "/quotes/" + idOf(post("/quotes", QUOTE));
    post(path + "/accept", null);
    String before = get(path).getResponse().getContentAsString();

    for (MvcTestResult refused :
        List.of(put(path, CONCRETE_QUOTE), post(path + "/accept", null))) {
      assertError(refused, 409, "quote.accepted");
    }
    assertThat(get(path)).bodyText().isEqualTo(before);
  }

  @Test
  void aQuoteCannotBeAcceptedTwiceAtTheSameTime() throws Exception {
    ExecutorService threads = Executors.newFixedThreadPool(2);
    try {
      for (int round = 0; round < 10; round++) {
        String path = "/quotes/" + idOf(post("/quotes", QUOTE)) + "/accept";
        CyclicBarrier start = new CyclicBarrier(2);
        Callable<Integer> accept =
            () -> {
              start.await();
              return post(path, null).getResponse().getStatus();
            };
        var results = threads.invokeAll(List.of(accept, accept));
        assertThat(List.of(results.get(0).get(), results.get(1).get()))
            .containsExactlyInAnyOrder(201, 409);
      }
    } finally {
      threads.shutdownNow();
    }
  }

  @Test
  void additionsAreDatedAndLeaveTheQuoteAsItWas() throws Exception {
    Instant start = Instant.now().minusSeconds(1);
    var accepted = post("/quotes/" + idOf(post("/quotes", QUOTE)) + "/accept", null);
    String path = "/projects/" + idOf(accepted);

    assertThat(post(path + "/additions", ADDITION)).hasStatus(201);
    assertThat(post(path + "/additions", ADDITION.replace("3,", "1,"))).hasStatus(201);

    var project = get(path);
    // 2 m of cable is 17.10: 75.00 + 17.10, then 25.00 + 17.10
    assertThat(project).bodyJson().extractingPath("$.additions[*].work.total").asArray()
        .containsExactly(92.1, 42.1);
    assertThat(project).bodyJson().extractingPath("$.total").isEqualTo(256.23);
    assertThat(Instant.parse(JsonPath.read(text(project), "$.additions[0].createdAt")))
        .isBetween(start, Instant.now().plus(Duration.ofSeconds(1)));
    assertThat(JsonPath.read(text(get(path)), "$.quote.work").toString())
        .isEqualTo(JsonPath.read(text(accepted), "$.quote.work").toString());
    assertThat(get("/projects")).bodyJson().extractingPath("$[0]").asMap()
        .containsEntry("additions", 2)
        .containsEntry("total", 256.23);
  }

  @Test
  void catalogueAndClientChangesDoNotAffectExistingQuotes() throws Exception {
    String draft = "/quotes/" + idOf(post("/quotes", QUOTE));
    String accepted = "/quotes/" + idOf(post("/quotes", QUOTE));
    String project = "/projects/" + idOf(post(accepted + "/accept", null));
    post(project + "/additions", ADDITION);
    List<String> paths = List.of(draft, accepted, project);
    List<String> before = paths.stream().map(path -> text(get(path))).toList();

    SERVICES.replace(CABLING, "8.55", "9.99");
    SERVICES.replace(CABLING, "Pozare cablu", "Alt nume");
    SERVICES.replace(CLIENT, "Ștefan Pop", "Alt client");

    assertThat(paths.stream().map(path -> text(get(path))).toList()).isEqualTo(before);
    // Accepting uses the prices the client has seen
    assertThat(post(draft + "/accept", null)).bodyJson().extractingPath("$.total").isEqualTo(122.03);
    // New work uses the new price: 2 x 9.99 + 75
    assertThat(post(project + "/additions", ADDITION)).bodyJson()
        .extractingPath("$.additions[1].work.total").isEqualTo(94.98);
  }

  @Test
  void savingADraftAgainUsesTheCurrentPrices() throws Exception {
    String path = "/quotes/" + idOf(post("/quotes", QUOTE));
    SERVICES.replace(CABLING, "8.55", "10.00");
    assertThat(put(path, QUOTE)).bodyJson().extractingPath("$.work.total").isEqualTo(130.0);
  }

  @ParameterizedTest
  @EnumSource(Problem.class)
  void withoutTheCatalogueNothingIsSaved(Problem problem) throws Exception {
    String path = "/quotes/" + idOf(post("/quotes", QUOTE));
    String accepted = "/quotes/" + idOf(post("/quotes", QUOTE));
    String project = "/projects/" + idOf(post(accepted + "/accept", null));
    String quotes = text(get("/quotes"));
    String before = text(get(path));

    SERVICES.breakDown("catalogue", problem);
    assertError(post("/quotes", QUOTE), 503, "service.unavailable");
    assertError(put(path, CONCRETE_QUOTE), 503, "service.unavailable");
    assertError(post(project + "/additions", ADDITION), 503, "service.unavailable");

    assertThat(text(get("/quotes"))).isEqualTo(quotes);
    assertThat(text(get(path))).isEqualTo(before);
    assertThat(post(path + "/accept", null)).hasStatus(201); // Needs no prices
  }

  @Test
  void withoutTheInterventionsServiceNoQuoteIsSaved() {
    SERVICES.breakDown("interventions", Problem.DOWN);
    assertError(post("/quotes", QUOTE), 503, "service.unavailable");
  }

  @ParameterizedTest
  @EnumSource(Problem.class)
  void withoutTheInventoryQuotesWorkButToolsAreUnknown(Problem problem) throws Exception {
    SERVICES.breakDown("inventory", problem);
    var created = post("/quotes", QUOTE);
    assertThat(created).hasStatus(201);
    assertThat(created).bodyJson().extractingPath("$.work.tools[*].availability").asArray()
        .containsExactly("unknown", "unknown");

    SERVICES.reset();
    assertThat(availability(get("/quotes/" + idOf(created)), "hammerDrill")).isEqualTo("available");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          "clientId": "1          | "clientId": "2          | clientId           | notFound
          "clientId"              | "client"                | clientId           | required
          "jobType": "cabling"    | "jobType": "roofing"    | jobType            | notFound
          "jobType": "cabling"    | "jobType": "../x"       | jobType            | invalidFormat
          "jobType": "cabling"    | "jobType": ""           | jobType            | required
          "answers"               | "answer"                | answers            | required
          "openings": 3           | "openings": 3.5         | answers.openings   | tooManyDecimals
          "wallType": "bca"       | "wallType": null        | answers.wallType   | required
          """)
  void refusesInvalidQuotes(String valid, String invalid, String field, String code) {
    assertThat(QUOTE).contains(valid);
    assertInvalid(post("/quotes", QUOTE.replace(valid, invalid)), field, code);
  }

  @Test
  void hidesQuotesAndProjectsOfOtherOwners() throws Exception {
    String quote = "/quotes/" + idOf(post("/quotes", QUOTE));
    String project =
        "/projects/" + idOf(post("/quotes/" + idOf(post("/quotes", QUOTE)) + "/accept", null));
    String other = token("someone-else");

    assertThat(send(HttpMethod.GET, "/quotes", null, other)).bodyJson().isEqualTo("[]");
    assertThat(send(HttpMethod.GET, "/projects", null, other)).bodyJson().isEqualTo("[]");
    assertError(send(HttpMethod.GET, quote, null, other), 404, "quote.notFound");
    assertError(send(HttpMethod.PUT, quote, QUOTE, other), 404, "quote.notFound");
    assertError(send(HttpMethod.POST, quote + "/accept", null, other), 404, "quote.notFound");
    assertError(send(HttpMethod.GET, project, null, other), 404, "project.notFound");
    assertError(
        send(HttpMethod.POST, project + "/additions", ADDITION, other), 404, "project.notFound");
    assertError(get("/quotes/" + UUID.randomUUID()), 404, "quote.notFound");
  }

  @ParameterizedTest
  @ValueSource(strings = {"/quotes", "/projects"})
  void needsAToken(String path) {
    assertThat(send(HttpMethod.GET, path, null, null)).hasStatus(401);
  }

  private static void assertError(MvcTestResult result, int status, String code) {
    assertThat(result).hasStatus(status);
    assertThat(result).bodyJson().extractingPath("$.code").isEqualTo(code);
  }

  private static String availability(MvcTestResult quote, String tool) {
    List<String> found =
        JsonPath.read(text(quote), "$.work.tools[?(@.code == '%s')].availability".formatted(tool));
    return found.get(0);
  }

  private static String workOf(MvcTestResult quote) {
    String text = text(quote);
    return text.substring(text.indexOf("\"work\":")).replaceFirst("\"answers\":\\{[^}]*}", "");
  }

  private static String text(MvcTestResult result) {
    try {
      return result.getResponse().getContentAsString(StandardCharsets.UTF_8);
    } catch (UnsupportedEncodingException exception) {
      throw new IllegalStateException(exception);
    }
  }
}
