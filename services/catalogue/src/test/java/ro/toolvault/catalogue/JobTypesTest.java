package ro.toolvault.catalogue;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;

/** Checks the job types of the real catalogue.yaml, but not its prices, which the user edits. */
class JobTypesTest extends CatalogueTest {

  @Test
  void listsTheJobTypesInTheOrderOfTheFile() {
    assertThat(get("/job-types")).bodyJson().isLenientlyEqualTo(
        """
        [{"code": "grounding", "name": {"ro": "Împământare", "en": "Grounding"}},
         {"code": "sockets", "name": {"ro": "Prize noi", "en": "New sockets"}},
         {"code": "panelInspection"}]
        """);
  }

  @Test
  void theWallTypeDecidesTheOperationAndTheTool() throws Exception {
    String sockets = get("/job-types/sockets").getResponse().getContentAsString();
    for (String[] expected :
        new String[][] {
          {"bca", "drillWallBca", "hammerDrill"}, {"concrete", "drillWallConcrete", "rotaryHammer"}
        }) {
      List<String> added =
          JsonPath.read(
              sockets,
              "$.questions[?(@.code == 'wallType')].choices[?(@.code == '%s')].adds[*].operation"
                  .formatted(expected[0]));
      assertThat(added).contains(expected[1]);
      List<String> tools =
          JsonPath.read(
              sockets,
              "$.operations[?(@.code == '%s')].toolTypes[*].code".formatted(expected[1]));
      assertThat(tools).contains(expected[2]);
    }
  }

  @Test
  void describesNumberQuestionsAndWhenToAskThem() {
    assertThat(get("/job-types/sockets"))
        .bodyJson()
        .extractingPath("$.questions[5]")
        .asMap()
        .containsEntry("code", "cableLength")
        .containsEntry("type", "number")
        .containsEntry("unit", "metre")
        .containsEntry("decimals", 1)
        .containsEntry("required", true)
        .containsEntry(
            "showWhen", Map.of("question", "workKind", "choices", List.of("new", "add", "change")));
  }

  @ParameterizedTest
  @ValueSource(strings = {"grounding", "sockets", "panelInspection"})
  void returnsOnlyTheOperationsOfTheJobType(String code) throws Exception {
    String jobType = get("/job-types/" + code).getResponse().getContentAsString();
    List<String> added = JsonPath.read(jobType, "$.questions..adds[*].operation");
    List<String> operations = JsonPath.read(jobType, "$.operations[*].code");
    assertThat(operations).doesNotHaveDuplicates().hasSameElementsAs(added).isNotEmpty();
  }

  @Test
  void answersUnknownJobTypesAndOtherOwners() {
    var unknown = get("/job-types/nothing");
    assertThat(unknown).hasStatus(404);
    assertThat(unknown).bodyJson().extractingPath("$.code").isEqualTo("jobType.notFound");

    String other = token("someone-else");
    assertThat(send(HttpMethod.GET, "/job-types", null, other)).bodyJson().isEqualTo("[]");
    assertThat(send(HttpMethod.GET, "/job-types/sockets", null, other)).hasStatus(404);
    assertThat(send(HttpMethod.GET, "/job-types", null, null)).hasStatus(401);
  }
}
