package ro.toolvault.catalogue;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import ro.toolvault.catalogue.CatalogueFile.OperationEntry;
import ro.toolvault.shared.Unit;

/** Work with a price, and what it needs. */
@Entity
class Operation {

  /** How much of a material one unit of the operation needs. */
  @Embeddable
  record NeededMaterial(
      @ManyToOne(fetch = FetchType.LAZY) Material material, BigDecimal quantity) {}

  @Id @GeneratedValue private UUID id;
  private String ownerId;
  private String code;
  private LocalizedText name;

  @Enumerated(EnumType.STRING)
  private Unit unit;

  private BigDecimal price;

  @ManyToMany
  @JoinTable(
      name = "operation_tool_type",
      joinColumns = @JoinColumn(name = "operation_id"),
      inverseJoinColumns = @JoinColumn(name = "tool_type_id"))
  @OrderColumn(name = "position")
  private List<ToolType> toolTypes;

  @ElementCollection
  @CollectionTable(
      name = "operation_material",
      joinColumns = @JoinColumn(name = "operation_id"))
  @OrderColumn(name = "position")
  private List<NeededMaterial> materials;

  protected Operation() {}

  Operation(
      String ownerId,
      OperationEntry entry,
      List<ToolType> toolTypes,
      List<NeededMaterial> materials) {
    this.ownerId = ownerId;
    this.code = entry.code();
    this.name = entry.name();
    this.unit = entry.unit();
    this.price = entry.price();
    this.toolTypes = toolTypes;
    this.materials = materials;
  }

  String code() {
    return code;
  }

  JobTypeResponse.Operation toResponse() {
    return new JobTypeResponse.Operation(
        code,
        name,
        unit,
        price,
        toolTypes.stream().map(ToolType::toResponse).toList(),
        materials.stream()
            .map(needed -> needed.material().toResponse(needed.quantity()))
            .toList());
  }
}
