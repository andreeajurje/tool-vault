package ro.toolvault.quoting.work;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import ro.toolvault.quoting.external.ToolAvailability;

/**
 * @param answers by question code: the code of a choice, or a number as text
 * @param total in RON
 */
public record WorkResponse(
    JobType jobType,
    Map<String, String> answers,
    List<Work.PricedOperation> operations,
    BigDecimal total,
    List<Tool> tools,
    List<Work.NeededMaterial> materials) {

  public record JobType(String code, LocalizedText name) {}

  /**
   * @param availability at the moment of the request, not when the quote was made
   */
  public record Tool(String code, LocalizedText name, ToolAvailability.Status availability) {}
}
