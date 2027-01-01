package ro.toolvault.quoting.work;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OrderColumn;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import ro.toolvault.quoting.external.ToolAvailability;
import ro.toolvault.shared.Unit;

/**
 * Calculated work with its own copy of names and prices: the content of a quote or of an addition.
 * It never changes. Editing a draft replaces it.
 */
@Entity
public class Work {

  /**
   * @param price in RON for one unit
   * @param total in RON, rounded to two decimals
   */
  @Embeddable
  public record PricedOperation(
      String code,
      LocalizedText name,
      @Enumerated(EnumType.STRING) Unit unit,
      BigDecimal price,
      BigDecimal quantity,
      BigDecimal total) {}

  @Embeddable
  public record NeededTool(String code, LocalizedText name) {}

  @Embeddable
  public record NeededMaterial(
      String code,
      LocalizedText name,
      @Enumerated(EnumType.STRING) Unit unit,
      BigDecimal quantity) {}

  @Id @GeneratedValue private UUID id;
  private String jobType;
  private LocalizedText name;
  private BigDecimal total;

  @ElementCollection
  @CollectionTable(name = "work_answer", joinColumns = @JoinColumn(name = "work_id"))
  @MapKeyColumn(name = "question")
  @Column(name = "answer")
  private Map<String, String> answers;

  @ElementCollection
  @CollectionTable(name = "work_operation", joinColumns = @JoinColumn(name = "work_id"))
  @OrderColumn(name = "position")
  private List<PricedOperation> operations;

  @ElementCollection
  @CollectionTable(name = "work_tool", joinColumns = @JoinColumn(name = "work_id"))
  @OrderColumn(name = "position")
  private List<NeededTool> tools;

  @ElementCollection
  @CollectionTable(name = "work_material", joinColumns = @JoinColumn(name = "work_id"))
  @OrderColumn(name = "position")
  private List<NeededMaterial> materials;

  protected Work() {}

  Work(
      String jobType,
      LocalizedText name,
      Map<String, String> answers,
      List<PricedOperation> operations,
      List<NeededTool> tools,
      List<NeededMaterial> materials) {
    this.jobType = jobType;
    this.name = name;
    this.answers = answers;
    this.operations = operations;
    this.tools = tools;
    this.materials = materials;
    // The sum of the rounded amounts, so the client gets the same total by adding them up
    this.total =
        operations.stream().map(PricedOperation::total).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public LocalizedText name() {
    return name;
  }

  public BigDecimal total() {
    return total;
  }

  public WorkResponse toResponse(ToolAvailability availability) {
    return new WorkResponse(
        new WorkResponse.JobType(jobType, name),
        new TreeMap<>(answers), // Always in the same order
        List.copyOf(operations),
        total,
        tools.stream()
            .map(
                tool ->
                    new WorkResponse.Tool(tool.code(), tool.name(), availability.of(tool.code())))
            .toList(),
        List.copyOf(materials));
  }
}
