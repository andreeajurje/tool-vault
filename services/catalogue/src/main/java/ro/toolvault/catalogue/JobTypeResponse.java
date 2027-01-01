package ro.toolvault.catalogue;

import java.math.BigDecimal;
import java.util.List;
import ro.toolvault.shared.Unit;

/**
 * Everything needed to ask the questions of a job type and to calculate a quote from the answers.
 *
 * @param operations the operations its questions can add
 */
record JobTypeResponse(
    String code, LocalizedText name, List<QuestionDetails> questions, List<Operation> operations) {

  /**
   * @param price in RON for one unit
   */
  record Operation(
      String code,
      LocalizedText name,
      Unit unit,
      BigDecimal price,
      List<ToolType> toolTypes,
      List<Material> materials) {}

  record ToolType(String code, LocalizedText name) {}

  /**
   * @param quantity for one unit of the operation
   */
  record Material(String code, LocalizedText name, Unit unit, BigDecimal quantity) {}
}
