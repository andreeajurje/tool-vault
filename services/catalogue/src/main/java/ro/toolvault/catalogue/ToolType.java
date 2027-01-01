package ro.toolvault.catalogue;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.util.UUID;
import ro.toolvault.catalogue.CatalogueFile.ToolTypeEntry;

@Entity
class ToolType {

  @Id @GeneratedValue private UUID id;
  private String ownerId;
  private String code;
  private LocalizedText name;

  protected ToolType() {}

  ToolType(String ownerId, ToolTypeEntry entry) {
    this.ownerId = ownerId;
    this.code = entry.code();
    this.name = entry.name();
  }

  JobTypeResponse.ToolType toResponse() {
    return new JobTypeResponse.ToolType(code, name);
  }
}
