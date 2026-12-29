package ro.toolvault.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

class AccessoriesTest extends InventoryTest {

  private static final String BATTERY = "/accessories/00000000-0000-4000-8200-000000000001";

  @Test
  void hasTheSampleAccessories() {
    assertThat(get(BATTERY)).bodyJson().isLenientlyEqualTo(
        """
        {"brand": "DeWalt", "code": "DCB205", "stock": 14, "minStock": 5, "price": 599.00}
        """);
    assertThat(get("/accessories")).bodyJson().extractingPath("$[*].code").asArray()
        .contains("DCB205", "A-93681", "DWA2T30P", "DC18RD", "DW4712", "DWST17807");
  }

  @Test
  void editingDoesNotChangeTheStock() throws Exception {
    String path = create(5);
    var edited = put(path, accessory(99).replace("Cablu", "Cablu 3x2,5"));
    assertThat(edited).hasStatusOk();
    assertThat(edited).bodyJson()
        .isLenientlyEqualTo("{\"name\": \"Cablu 3x2,5\", \"stock\": 5}");
  }

  @Test
  void adjustsTheStockButNeverBelowZero() throws Exception {
    String path = create(5);
    assertThat(adjust(path, 3)).bodyJson().extractingPath("$.stock").isEqualTo(8);
    assertThat(adjust(path, -8)).bodyJson().extractingPath("$.stock").isEqualTo(0);

    var refused = adjust(path, -1);
    assertThat(refused).hasStatus(409);
    assertThat(refused).bodyJson().extractingPath("$.code").isEqualTo("stock.insufficient");
    assertThat(get(path)).bodyJson().extractingPath("$.stock").isEqualTo(0);
  }

  @Test
  void twoChangesAtTheSameTimeCannotTakeTheSameLastItem() throws Exception {
    ExecutorService threads = Executors.newFixedThreadPool(2);
    try {
      for (int round = 0; round < 20; round++) {
        String path = create(1);
        CyclicBarrier start = new CyclicBarrier(2);
        Callable<Integer> takeOne =
            () -> {
              start.await();
              return adjust(path, -1).getResponse().getStatus();
            };
        var results = threads.invokeAll(List.of(takeOne, takeOne));

        assertThat(List.of(results.get(0).get(), results.get(1).get()))
            .containsExactlyInAnyOrder(200, 409);
        assertThat(get(path)).bodyJson().extractingPath("$.stock").isEqualTo(0);
      }
    } finally {
      threads.shutdownNow();
    }
  }

  @ParameterizedTest
  @CsvSource({
    "'\"stock\": 1', '\"stock\": -1', stock, tooSmall",
    "'\"stock\": 1', '\"stock\": 1.5', stock, invalidFormat",
    "'\"name\": \"Cablu\"', '\"code\": \"X\"', name, required",
    "'\"price\": 2.50', '\"price\": 2.555', price, invalidFormat",
    "'\"price\": 2.50', '\"price\": -1', price, tooSmall",
  })
  void refusesInvalidAccessories(String valid, String invalid, String field, String code) {
    assertThat(accessory(1)).contains(valid);
    assertInvalid(post("/accessories", accessory(1).replace(valid, invalid)), field, code);
  }

  @Test
  void refusesInvalidAdjustments() {
    assertInvalid(post(BATTERY + "/stock-adjustments", "{}"), "change", "required");
    assertInvalid(
        post(BATTERY + "/stock-adjustments", "{\"change\": 2000000}"), "change", "tooLarge");
  }

  private MvcTestResult adjust(String path, int change) {
    return post(path + "/stock-adjustments", "{\"change\": %d}".formatted(change));
  }

  private String create(int stock) throws Exception {
    var created = post("/accessories", accessory(stock));
    assertThat(created).hasStatus(201);
    return "/accessories/" + idOf(created);
  }

  private static String accessory(int stock) {
    return """
        {"name": "Cablu", "category": "category.general", "stock": %d, "price": 2.50}
        """
        .formatted(stock);
  }
}
