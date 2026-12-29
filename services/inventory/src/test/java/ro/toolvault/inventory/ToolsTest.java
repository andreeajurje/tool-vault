package ro.toolvault.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpMethod;

class ToolsTest extends InventoryTest {

  private static final String DRILL = "/tools/00000000-0000-4000-8100-000000000001";
  private static final String TOOL =
      """
      {"brand": "Bosch", "name": "Bormașină", "category": "category.drills",
       "toolType": "hammerDrill", "serialNumber": "SN-1", "purchaseDate": "2026-02-28",
       "warrantyMonths": 24, "compatibleAccessories": [{"name": "Baterie", "code": "B1"}]}
      """;

  @Test
  void hasTheSampleTools() {
    assertThat(get(DRILL)).bodyJson().isLenientlyEqualTo(
        """
        {"brand": "DeWalt", "code": "DCD796B", "toolType": "hammerDrill",
         "serialNumber": "DW-9834211-X", "purchaseDate": "2024-03-15", "warrantyMonths": 36,
         "compatibleAccessories": [{"code": "DCB205"}, {"code": "DCB115"}, {"code": "DWA2T40IR"}],
         "maintenance": {"status": "available", "dropOffDate": null, "pickUpDate": null}}
        """);
    assertThat(get("/tools")).bodyJson().extractingPath("$[*].code").asArray()
        .contains("DCD796B", "DCF887B", "DCS570B", "DCG405B", "DCS356B")
        .contains("XPH14Z", "XDT16Z", "XSH06Z", "XAG04Z", "HR2470");
  }

  @Test
  void createsAndUpdatesATool() throws Exception {
    var created = post("/tools", TOOL);
    assertThat(created).hasStatus(201);
    assertThat(created).bodyJson().isLenientlyEqualTo(TOOL);
    String path = "/tools/" + idOf(created);

    String changed = TOOL.replace("SN-1", "SN-2").replace("Baterie", "Încărcător");
    assertThat(put(path, changed)).hasStatusOk();
    assertThat(get(path)).bodyJson().isLenientlyEqualTo(changed);
    assertThat(get("/tools")).bodyJson().extractingPath("$[0].serialNumber").isEqualTo("SN-2");
  }

  @Test
  void setsMaintenanceAndKeepsItWhenTheToolIsEdited() throws Exception {
    String path = "/tools/" + idOf(post("/tools", TOOL));
    String maintenance =
        """
        {"status": "inMaintenance", "dropOffDate": "2026-03-01", "pickUpDate": "2026-03-10"}
        """;
    assertThat(put(path + "/maintenance", maintenance)).hasStatusOk();
    assertThat(put(path, TOOL)).hasStatusOk();
    assertThat(get(path)).bodyJson()
        .isLenientlyEqualTo("{\"maintenance\": " + maintenance + "}");

    assertThat(put(path + "/maintenance", "{\"status\": \"available\"}")).bodyJson()
        .extractingPath("$.maintenance.dropOffDate").isNull();
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          {"status": "available", "dropOffDate": "2026-03-10", "pickUpDate": "2026-03-01"} | pickUpDate | beforeDropOffDate
          {"dropOffDate": "2026-03-10"}                         | status      | required
          {"status": "broken"}                                  | status      | invalidFormat
          {"status": "available", "dropOffDate": "2026-02-30"}  | dropOffDate | invalidFormat
          """)
  void refusesInvalidMaintenance(String body, String field, String code) {
    assertInvalid(put(DRILL + "/maintenance", body), field, code);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          "name": "Bormașină"         | "name": "  "              | name           | required
          "toolType": "hammerDrill"   | "code": "X"               | toolType       | required
          "toolType": "hammerDrill"   | "toolType": "Hammer drill"| toolType       | invalidFormat
          "warrantyMonths": 24        | "warrantyMonths": -1      | warrantyMonths | tooSmall
          "warrantyMonths": 24        | "warrantyMonths": "long"  | warrantyMonths | invalidFormat
          "purchaseDate": "2026-02-28"| "purchaseDate": "28.02"   | purchaseDate   | invalidFormat
          "serialNumber": "SN-1"      | "manualUrl": "javascript:alert(1)" | manualUrl | invalidFormat
          "name": "Baterie"           | "name": ""                | compatibleAccessories[0].name | required
          """)
  void refusesInvalidTools(String valid, String invalid, String field, String code) {
    assertThat(TOOL).contains(valid);
    assertInvalid(post("/tools", TOOL.replace(valid, invalid)), field, code);
  }

  @Test
  void reportsTooLongTextAndBrokenJson() {
    assertInvalid(post("/tools", TOOL.replace("SN-1", "x".repeat(101))), "serialNumber", "tooLong");
    var broken = post("/tools", "{\"name\": ");
    assertThat(broken).hasStatus(400);
    assertThat(broken).bodyJson().extractingPath("$.code").isEqualTo("request.malformed");
  }

  @Test
  void hidesToolsOfOtherOwners() {
    String other = token("someone-else");
    assertThat(send(HttpMethod.GET, "/tools", null, other)).bodyJson().isEqualTo("[]");
    var result = send(HttpMethod.PUT, DRILL, TOOL, other);
    assertThat(result).hasStatus(404);
    assertThat(result).bodyJson().extractingPath("$.code").isEqualTo("tool.notFound");
  }

  @Test
  void answersUnknownAndInvalidIds() {
    assertThat(get("/tools/" + UUID.randomUUID())).hasStatus(404);
    assertInvalid(get("/tools/abc"), "id", "invalidFormat");
    var unknownPath = get("/nothing");
    assertThat(unknownPath).hasStatus(404);
    assertThat(unknownPath).bodyJson().extractingPath("$.code").isEqualTo("request.notFound");
  }
}
