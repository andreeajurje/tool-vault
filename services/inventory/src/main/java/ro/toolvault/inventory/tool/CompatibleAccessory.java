package ro.toolvault.inventory.tool;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A product that fits a tool. The user doesn't necessarily own it. */
@Embeddable
public record CompatibleAccessory(
    @NotBlank @Size(max = 200) String name, @Size(max = 100) String code) {}
