package ro.toolvault.interventions;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpMethod;

class ClientsTest extends InterventionsTest {

  private static final String CLIENT =
      """
      {"name": "Ștefan Pop", "phone": "0700 000 000", "email": "stefan@example.com",
       "address": "Str. Exemplu 1, Cluj-Napoca", "documentLanguage": "ro"}
      """;

  @Test
  void createsAndUpdatesAClient() throws Exception {
    var created = post("/clients", CLIENT);
    assertThat(created).hasStatus(201);
    assertThat(created).bodyJson().isLenientlyEqualTo(CLIENT);
    String path = "/clients/" + idOf(created);

    String changed = CLIENT.replace("\"ro\"", "\"en\"").replace("Exemplu 1", "Exemplu 2");
    assertThat(put(path, changed)).hasStatusOk();
    assertThat(get(path)).bodyJson().isLenientlyEqualTo(changed);
  }

  @Test
  void listsClientsByName() {
    String owner = token("owner-with-two-clients");
    for (String name : new String[] {"Maria", "Ana"}) {
      send(HttpMethod.POST, "/clients", CLIENT.replace("Ștefan Pop", name), owner);
    }
    assertThat(send(HttpMethod.GET, "/clients", null, owner))
        .bodyJson()
        .extractingPath("$[*].name")
        .asArray()
        .containsExactly("Ana", "Maria");
  }

  @Test
  void onlyTheNameAndTheLanguageAreRequired() {
    assertThat(post("/clients", "{\"name\": \"Ana\", \"documentLanguage\": \"en\"}"))
        .hasStatus(201);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          "name": "Ștefan Pop"        | "name": " "               | name             | required
          "email": "stefan@example.com" | "email": "stefan"       | email            | invalidFormat
          "documentLanguage": "ro"    | "documentLanguage": "de"  | documentLanguage | invalidFormat
          "documentLanguage": "ro"    | "documentLanguage": null  | documentLanguage | required
          """)
  void refusesInvalidClients(String valid, String invalid, String field, String code) {
    assertThat(CLIENT).contains(valid);
    assertInvalid(post("/clients", CLIENT.replace(valid, invalid)), field, code);
  }

  @Test
  void hidesClientsOfOtherOwners() throws Exception {
    String path = "/clients/" + idOf(post("/clients", CLIENT));
    String other = token("someone-else");
    assertThat(send(HttpMethod.GET, "/clients", null, other)).bodyJson().isEqualTo("[]");
    assertThat(send(HttpMethod.PUT, path, CLIENT, other)).hasStatus(404);

    var unknown = get("/clients/" + UUID.randomUUID());
    assertThat(unknown).hasStatus(404);
    assertThat(unknown).bodyJson().extractingPath("$.code").isEqualTo("client.notFound");
  }

  @Test
  void needsAToken() {
    assertThat(send(HttpMethod.GET, "/clients", null, null)).hasStatus(401);
  }
}
