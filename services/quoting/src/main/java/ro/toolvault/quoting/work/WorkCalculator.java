package ro.toolvault.quoting.work;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import ro.toolvault.quoting.external.JobType;
import ro.toolvault.quoting.work.Work.NeededMaterial;
import ro.toolvault.quoting.work.Work.NeededTool;
import ro.toolvault.quoting.work.Work.PricedOperation;
import ro.toolvault.shared.Unit;
import ro.toolvault.shared.error.ApiException;

/**
 * Calculates operations, prices, tools and materials from the answers to a job type's questions.
 *
 * <p>Rounding: quantities have three decimals and amounts two, both rounded half up. Each operation's
 * amount is its rounded quantity times the price, so the numbers on the quote agree with each other.
 * Materials are rounded up, and to whole numbers when they are sold by the piece.
 */
public final class WorkCalculator {

  private static final int QUANTITY_DECIMALS = 3;
  private static final int MONEY_DECIMALS = 2;

  private WorkCalculator() {}

  /**
   * @throws ApiException if an answer is wrong or missing, or if the answers add no operations
   */
  public static Work calculate(JobType jobType, Map<String, String> givenAnswers) {
    Answers answers = new Answers(jobType.questions(), givenAnswers);

    Map<String, BigDecimal> quantities = new LinkedHashMap<>();
    for (JobType.Rule rule : answers.rules()) {
      quantities.merge(rule.operation(), answers.quantityOf(rule), BigDecimal::add);
    }

    Map<String, JobType.Operation> catalogue =
        jobType.operations().stream()
            .collect(Collectors.toMap(JobType.Operation::code, Function.identity()));
    List<PricedOperation> operations = new ArrayList<>();
    Map<String, NeededTool> tools = new LinkedHashMap<>();
    Map<String, NeededMaterial> materials = new LinkedHashMap<>();
    quantities.forEach(
        (code, exactQuantity) -> {
          BigDecimal quantity = exactQuantity.setScale(QUANTITY_DECIMALS, RoundingMode.HALF_UP);
          if (quantity.signum() == 0) {
            return;
          }
          JobType.Operation operation = catalogue.get(code);
          operations.add(price(operation, quantity));
          for (JobType.ToolType tool : operation.toolTypes()) {
            tools.putIfAbsent(tool.code(), new NeededTool(tool.code(), tool.name()));
          }
          for (JobType.Material material : operation.materials()) {
            materials.merge(
                material.code(),
                new NeededMaterial(
                    material.code(),
                    material.name(),
                    material.unit(),
                    material.quantity().multiply(quantity)),
                WorkCalculator::add);
          }
        });
    if (operations.isEmpty()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "quote.noOperations");
    }
    return new Work(
        jobType.code(),
        jobType.name(),
        answers.texts(),
        operations,
        List.copyOf(tools.values()),
        materials.values().stream().map(WorkCalculator::roundUp).toList());
  }

  private static PricedOperation price(JobType.Operation operation, BigDecimal quantity) {
    return new PricedOperation(
        operation.code(),
        operation.name(),
        operation.unit(),
        operation.price(),
        quantity,
        operation.price().multiply(quantity).setScale(MONEY_DECIMALS, RoundingMode.HALF_UP));
  }

  private static NeededMaterial add(NeededMaterial first, NeededMaterial second) {
    return new NeededMaterial(
        first.code(), first.name(), first.unit(), first.quantity().add(second.quantity()));
  }

  /** Only the combined quantity is rounded. Two half boxes are one box, not two. */
  private static NeededMaterial roundUp(NeededMaterial material) {
    boolean whole = material.unit() == Unit.PIECE || material.unit() == Unit.SET;
    BigDecimal quantity =
        material
            .quantity()
            .setScale(whole ? 0 : QUANTITY_DECIMALS, RoundingMode.UP)
            .setScale(QUANTITY_DECIMALS);
    return new NeededMaterial(material.code(), material.name(), material.unit(), quantity);
  }
}
