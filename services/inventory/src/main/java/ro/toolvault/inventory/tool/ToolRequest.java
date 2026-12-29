package ro.toolvault.inventory.tool;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/**
 * The fields of a tool that the user can edit.
 *
 * @param toolType a code such as {@code rotaryHammer}. The catalogue uses the same codes.
 */
record ToolRequest(
    @NotBlank @Size(max = 100) String brand,
    @NotBlank @Size(max = 200) String name,
    @Size(max = 100) String code,
    @NotBlank @Size(max = 100) String category,
    @NotBlank @Size(max = 50) @Pattern(regexp = "([a-z][a-zA-Z0-9]*)?") String toolType,
    @Size(max = 100) String batteryPlatform,
    @Size(max = 2000) @Pattern(regexp = "https?://.+") String image,
    @Size(max = 2000) String description,
    @Size(max = 2000) @Pattern(regexp = "https?://.+") String manualUrl,
    @Size(max = 100) String serialNumber,
    LocalDate purchaseDate,
    @Min(0) @Max(1200) Integer warrantyMonths,
    @Size(max = 100) List<@NotNull @Valid CompatibleAccessory> compatibleAccessories) {

  ToolRequest {
    compatibleAccessories = compatibleAccessories == null ? List.of() : compatibleAccessories;
  }
}
