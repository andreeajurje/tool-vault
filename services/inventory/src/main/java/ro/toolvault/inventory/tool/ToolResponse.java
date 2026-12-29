package ro.toolvault.inventory.tool;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

record ToolResponse(
    UUID id,
    String brand,
    String name,
    String code,
    String category,
    String toolType,
    String batteryPlatform,
    String image,
    String description,
    String manualUrl,
    String serialNumber,
    LocalDate purchaseDate,
    Integer warrantyMonths,
    List<CompatibleAccessory> compatibleAccessories,
    Maintenance maintenance) {}
