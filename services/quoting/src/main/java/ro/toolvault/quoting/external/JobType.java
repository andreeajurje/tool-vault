package ro.toolvault.quoting.external;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;
import ro.toolvault.quoting.work.LocalizedText;
import ro.toolvault.shared.Unit;

/** A job type as the catalogue service returns it, which also describes the fields. */
public record JobType(
    String code, LocalizedText name, List<Question> questions, List<Operation> operations) {

  public enum QuestionType {
    @JsonProperty("choice")
    CHOICE,
    @JsonProperty("number")
    NUMBER
  }

  public record Question(
      String code,
      QuestionType type,
      boolean required,
      BigDecimal min,
      BigDecimal max,
      Integer decimals,
      Condition showWhen,
      List<Choice> choices,
      List<Rule> adds) {}

  public record Condition(String question, List<String> choices) {}

  public record Choice(String code, List<Rule> adds) {}

  public record Rule(String operation, BigDecimal quantity, List<String> times) {}

  public record Operation(
      String code,
      LocalizedText name,
      Unit unit,
      BigDecimal price,
      List<ToolType> toolTypes,
      List<Material> materials) {}

  public record ToolType(String code, LocalizedText name) {}

  public record Material(String code, LocalizedText name, Unit unit, BigDecimal quantity) {}
}
