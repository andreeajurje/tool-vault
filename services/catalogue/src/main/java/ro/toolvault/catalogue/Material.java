package ro.toolvault.catalogue;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.util.UUID;
import ro.toolvault.catalogue.CatalogueFile.MaterialEntry;
import ro.toolvault.shared.Unit;

@Entity
class Material {

  @Id @GeneratedValue private UUID id;
  private String ownerId;
  private String code;
  private LocalizedText name;

  @Enumerated(EnumType.STRING)
  private Unit unit;

  protected Material() {}

  Material(String ownerId, MaterialEntry entry) {
    this.ownerId = ownerId;
    this.code = entry.code();
    this.name = entry.name();
    this.unit = entry.unit();
  }

  JobTypeResponse.Material toResponse(BigDecimal quantity) {
    return new JobTypeResponse.Material(code, name, unit, quantity);
  }
}
