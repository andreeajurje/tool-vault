package ro.toolvault.inventory.tool;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
class Tool {

  @Id @GeneratedValue private UUID id;
  private String ownerId;
  private Instant createdAt;
  private String brand;
  private String name;
  private String code;
  private String category;
  private String toolType;
  private String batteryPlatform;
  private String image;
  private String description;
  private String manualUrl;
  private String serialNumber;
  private LocalDate purchaseDate;
  private Integer warrantyMonths;

  @ElementCollection
  @CollectionTable(
      name = "tool_compatible_accessory",
      joinColumns = @JoinColumn(name = "tool_id"))
  @OrderColumn(name = "position")
  private List<CompatibleAccessory> compatibleAccessories = new ArrayList<>();

  @Embedded private Maintenance maintenance = Maintenance.NONE;

  protected Tool() {}

  Tool(String ownerId, ToolRequest request) {
    this.ownerId = ownerId;
    this.createdAt = Instant.now();
    update(request);
  }

  void update(ToolRequest request) {
    brand = request.brand();
    name = request.name();
    code = request.code();
    category = request.category();
    toolType = request.toolType();
    batteryPlatform = request.batteryPlatform();
    image = request.image();
    description = request.description();
    manualUrl = request.manualUrl();
    serialNumber = request.serialNumber();
    purchaseDate = request.purchaseDate();
    warrantyMonths = request.warrantyMonths();
    compatibleAccessories.clear();
    compatibleAccessories.addAll(request.compatibleAccessories());
  }

  void setMaintenance(Maintenance maintenance) {
    this.maintenance = maintenance;
  }

  ToolResponse toResponse() {
    return new ToolResponse(
        id,
        brand,
        name,
        code,
        category,
        toolType,
        batteryPlatform,
        image,
        description,
        manualUrl,
        serialNumber,
        purchaseDate,
        warrantyMonths,
        List.copyOf(compatibleAccessories),
        maintenance);
  }
}
