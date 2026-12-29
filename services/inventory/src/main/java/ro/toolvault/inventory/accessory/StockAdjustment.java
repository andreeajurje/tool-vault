package ro.toolvault.inventory.accessory;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * @param change how much to add, or to take when negative
 */
record StockAdjustment(
    @NotNull @Min(-Accessory.MAX_STOCK) @Max(Accessory.MAX_STOCK) Integer change) {}
