package ro.toolvault.quoting.work;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.core.io.ClassPathResource;
import ro.toolvault.quoting.external.JobType;
import ro.toolvault.quoting.external.ToolAvailability;
import ro.toolvault.shared.error.ApiError;
import ro.toolvault.shared.error.ApiException;
import tools.jackson.databind.json.JsonMapper;

/** Uses the job type in cabling.json, which has the format of the catalogue service. */
class WorkCalculatorTest {

  private static final JobType CABLING = read();

  private static final Map<String, String> NEW_IN_BCA =
      Map.of(
          "workKind", "new", "wallType", "bca", "openings", "3", "sockets", "0", "cableLength", "0");

  @Test
  void bcaAndConcreteNeedOtherOperationsToolsAndPrices() {
    WorkResponse bca = calculate(NEW_IN_BCA);
    assertThat(amounts(bca)).containsEntry("drillBca", "75.00").doesNotContainKey("drillConcrete");
    assertThat(toolCodes(bca)).containsExactly("hammerDrill", "vacuum");

    WorkResponse concrete = calculate(with(NEW_IN_BCA, "wallType", "concrete", "rebar", "no"));
    assertThat(amounts(concrete))
        .containsEntry("drillConcrete", "180.00")
        .doesNotContainKey("drillBca");
    assertThat(toolCodes(concrete)).containsExactly("rotaryHammer", "vacuum");
  }

  @Test
  void quantitiesAreFixedOrComeFromNumbers() {
    WorkResponse work =
        calculate(
            with(NEW_IN_BCA, "wallType", "concrete", "rebar", "yes", "openings", "7"));
    assertThat(quantities(work))
        .containsEntry("cutRebar", "1.000") // Fixed
        .containsEntry("layCable", "2.000") // Fixed, more than one
        .containsEntry("drillConcrete", "7.000"); // Entered
  }

  @Test
  void dimensionsAreMultiplied() {
    WorkResponse work = calculate(with(NEW_IN_BCA, "width", "40", "height", "60"));
    assertThat(quantities(work)).containsEntry("cutNiche", "0.240");
    assertThat(amounts(work)).containsEntry("cutNiche", "96.00");
    // One dimension is not enough
    assertThat(quantities(calculate(with(NEW_IN_BCA, "width", "40")))).doesNotContainKey("cutNiche");
  }

  @Test
  void zeroAddsNothing() {
    WorkResponse work = calculate(with(NEW_IN_BCA, "openings", "0"));
    assertThat(amounts(work)).containsOnlyKeys("layCable");
    assertThat(work.tools()).isEmpty();
  }

  @Test
  void combinesTheSameOperationToolAndMaterial() {
    WorkResponse work = calculate(with(NEW_IN_BCA, "sockets", "2", "cableLength", "3.5"));

    // 2 m for new work and 3.5 m entered
    assertThat(quantities(work))
        .containsExactly(
            Map.entry("layCable", "5.500"),
            Map.entry("drillBca", "3.000"),
            Map.entry("fitSocket", "2.000"));
    // Drilling and fitting both need the vacuum cleaner
    assertThat(toolCodes(work)).containsExactly("hammerDrill", "vacuum", "screwdriver");
    // Clips: 5.5 x 0.3 + 2 x 0.4 = 2.45, rounded up only after adding.
    assertThat(materials(work)).isEqualTo(Map.of("cable", "6.050", "clip", "3.000"));
  }

  @Test
  void piecesAreRoundedUpAfterCombining() {
    // 4 x 0.3 + 2 x 0.4 = 2. Rounding each part up would give 2 + 1 = 3.
    WorkResponse work = calculate(with(NEW_IN_BCA, "sockets", "2", "cableLength", "2"));
    assertThat(materials(work)).containsEntry("clip", "2.000");
  }

  @Test
  void roundsEachAmountHalfUpAndAddsTheRoundedAmounts() {
    // 5.5 x 8.55 = 47.025. As a floating point number this would become 47.02.
    WorkResponse work = calculate(with(NEW_IN_BCA, "cableLength", "3.5"));
    assertThat(amounts(work)).containsEntry("layCable", "47.03");
    assertThat(work.total()).isEqualTo(new BigDecimal("122.03"));

    // 13 x 17 cm = 0.0221 m², shown as 0.022, and the amount matches what is shown
    WorkResponse niche = calculate(with(NEW_IN_BCA, "width", "13", "height", "17"));
    assertThat(quantities(niche)).containsEntry("cutNiche", "0.022");
    assertThat(amounts(niche)).containsEntry("cutNiche", "8.80");
  }

  @Test
  void leavesOutAnswersToQuestionsThatAreNotAsked() {
    // "rebar" depends on "wallType", which isn't asked for replacements
    WorkResponse work =
        calculate(
            with(
                NEW_IN_BCA,
                "workKind", "replace", "wallType", "concrete", "rebar", "yes", "sockets", "2"));
    assertThat(quantities(work)).containsOnlyKeys("removeSocket", "fitSocket");
    assertThat(work.answers())
        .isEqualTo(Map.of("workKind", "replace", "sockets", "2", "cableLength", "0.0"));
  }

  @ParameterizedTest
  @CsvSource({
    "workKind, , required",
    "wallType, , required",
    "wallType, brick, invalidFormat",
    "openings, '', required",
    "openings, many, invalidFormat",
    "openings, '3,5', invalidFormat",
    "openings, 1.5, tooManyDecimals",
    "openings, -1, tooSmall",
    "openings, 51, tooLarge",
    "openings, 1e999999999, tooLarge",
    "openings, 1e-999999999, tooManyDecimals",
    "openings, 000000000000000000000000000000000000000000000000001, tooLong",
    "cableLength, 2.55, tooManyDecimals",
    "nothing, 1, unknown",
  })
  void refusesWrongAnswers(String question, String answer, String code) {
    assertThat(problems(with(NEW_IN_BCA, question, answer)))
        .contains(new ApiError.Field("answers." + question, code));
  }

  @Test
  void reportsAllWrongAnswersAtOnce() {
    assertThat(problems(Map.of("workKind", "new", "openings", "99")))
        .containsExactly(
            new ApiError.Field("answers.wallType", "required"),
            new ApiError.Field("answers.openings", "tooLarge"),
            new ApiError.Field("answers.sockets", "required"),
            new ApiError.Field("answers.cableLength", "required"));
  }

  @Test
  void acceptsNumbersWrittenInOtherWays() {
    WorkResponse work = calculate(with(NEW_IN_BCA, "openings", "3.0", "cableLength", " 1e1 "));
    assertThat(work.answers()).containsEntry("openings", "3").containsEntry("cableLength", "10.0");
  }

  @Test
  void refusesWorkWithoutOperations() {
    var nothing = Map.of("workKind", "replace", "sockets", "0", "cableLength", "0");
    var refused = catchThrowableOfType(ApiException.class, () -> calculate(nothing));
    assertThat(refused.error().code()).isEqualTo("quote.noOperations");
  }

  private static WorkResponse calculate(Map<String, String> answers) {
    return WorkCalculator.calculate(CABLING, answers)
        .toResponse(tool -> ToolAvailability.Status.AVAILABLE);
  }

  private static List<ApiError.Field> problems(Map<String, String> answers) {
    return catchThrowableOfType(ApiException.class, () -> calculate(answers)).error().fields();
  }

  private static Map<String, String> with(Map<String, String> answers, String... changes) {
    Map<String, String> changed = new HashMap<>(answers);
    for (int i = 0; i < changes.length; i += 2) {
      changed.put(changes[i], changes[i + 1]);
    }
    return changed;
  }

  private static Map<String, String> amounts(WorkResponse work) {
    Map<String, String> amounts = new LinkedHashMap<>();
    work.operations().forEach(line -> amounts.put(line.code(), line.total().toPlainString()));
    return amounts;
  }

  private static Map<String, String> quantities(WorkResponse work) {
    Map<String, String> quantities = new LinkedHashMap<>();
    work.operations().forEach(line -> quantities.put(line.code(), line.quantity().toPlainString()));
    return quantities;
  }

  private static Map<String, String> materials(WorkResponse work) {
    Map<String, String> materials = new HashMap<>();
    work.materials().forEach(line -> materials.put(line.code(), line.quantity().toPlainString()));
    return materials;
  }

  private static List<String> toolCodes(WorkResponse work) {
    return work.tools().stream().map(WorkResponse.Tool::code).toList();
  }

  private static JobType read() {
    try (var content = new ClassPathResource("cabling.json").getInputStream()) {
      return new JsonMapper().readValue(content, JobType.class);
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
  }
}
