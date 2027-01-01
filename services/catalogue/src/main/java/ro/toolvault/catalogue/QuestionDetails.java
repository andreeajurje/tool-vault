package ro.toolvault.catalogue;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import ro.toolvault.shared.Unit;

/**
 * A question of a job type, written the same way in catalogue.yaml and in the API.
 *
 * @param required true unless the file says otherwise
 * @param unit what a number measures
 * @param min smallest number allowed
 * @param max largest number allowed
 * @param decimals how many decimals a number can have, 0 for whole numbers
 * @param showWhen null if the question is always asked
 * @param choices the possible answers of a choice question
 * @param adds the operations that answering a number question adds
 */
public record QuestionDetails(
    @NotBlank String code,
    @NotNull @Valid LocalizedText name,
    @NotNull Type type,
    Boolean required,
    Unit unit,
    @DecimalMin("0") @Digits(integer = 6, fraction = 3) BigDecimal min,
    @Digits(integer = 6, fraction = 3) BigDecimal max,
    @Min(0) @Max(3) Integer decimals,
    @Valid Condition showWhen,
    List<@NotNull @Valid Choice> choices,
    List<@NotNull @Valid Rule> adds) {

  public enum Type {
    @JsonProperty("choice")
    CHOICE,
    @JsonProperty("number")
    NUMBER
  }

  /** The question is asked only if an earlier question has one of these answers. */
  public record Condition(@NotBlank String question, @NotEmpty List<@NotBlank String> choices) {}

  public record Choice(
      @NotBlank String code, @NotNull @Valid LocalizedText name, List<@NotNull @Valid Rule> adds) {

    public Choice {
      adds = adds == null ? List.of() : adds;
    }
  }

  /**
   * Adds an operation. Its quantity is {@code quantity}, multiplied by the answers to all questions in
   * {@code times}. Without an answer to one of them, nothing is added.
   *
   * @param quantity 1 unless the file says otherwise
   */
  public record Rule(
      @NotBlank String operation,
      @DecimalMin(value = "0", inclusive = false) @Digits(integer = 6, fraction = 6)
          BigDecimal quantity,
      List<@NotBlank String> times) {

    public Rule {
      quantity = quantity == null ? BigDecimal.ONE : quantity;
      times = times == null ? List.of() : times;
    }
  }

  public QuestionDetails {
    required = required == null ? Boolean.TRUE : required;
    choices = choices == null ? List.of() : choices;
    adds = adds == null ? List.of() : adds;
  }
}
