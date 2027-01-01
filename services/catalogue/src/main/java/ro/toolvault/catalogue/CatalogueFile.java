package ro.toolvault.catalogue;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import ro.toolvault.shared.Unit;

/** The content of catalogue.yaml. Parts refer to each other by code. */
record CatalogueFile(
    @NotEmpty List<@NotNull @Valid ToolTypeEntry> toolTypes,
    @NotEmpty List<@NotNull @Valid MaterialEntry> materials,
    @NotEmpty List<@NotNull @Valid OperationEntry> operations,
    @NotEmpty List<@NotNull @Valid JobTypeEntry> jobTypes) {

  record ToolTypeEntry(@NotBlank String code, @NotNull @Valid LocalizedText name) {}

  record MaterialEntry(
      @NotBlank String code, @NotNull @Valid LocalizedText name, @NotNull Unit unit) {}

  /**
   * @param price in RON for one unit
   */
  record OperationEntry(
      @NotBlank String code,
      @NotNull @Valid LocalizedText name,
      @NotNull Unit unit,
      @NotNull @DecimalMin("0") @Digits(integer = 8, fraction = 2) BigDecimal price,
      List<@NotBlank String> toolTypes,
      List<@NotNull @Valid NeededMaterial> materials) {

    OperationEntry {
      toolTypes = toolTypes == null ? List.of() : toolTypes;
      materials = materials == null ? List.of() : materials;
    }
  }

  /**
   * @param quantity for one unit of the operation
   */
  record NeededMaterial(
      @NotBlank String material,
      @NotNull @DecimalMin(value = "0", inclusive = false) @Digits(integer = 6, fraction = 3)
          BigDecimal quantity) {}

  record JobTypeEntry(
      @NotBlank String code,
      @NotNull @Valid LocalizedText name,
      @NotEmpty List<@NotNull @Valid QuestionDetails> questions) {}
}
