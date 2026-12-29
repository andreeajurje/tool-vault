package ro.toolvault.inventory.accessory;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * The fields of an accessory that the user can edit.
 *
 * @param stock the stock of a new accessory. Updates ignore it, because stock then changes only
 *     through adjustments. That way an edit can't overwrite a stock change made at the same time.
 * @param minStock at or below this stock it is time to reorder. 0 means never.
 * @param price in RON
 */
record AccessoryRequest(
    @Size(max = 100) String brand,
    @NotBlank @Size(max = 200) String name,
    @Size(max = 100) String code,
    @NotBlank @Size(max = 100) String category,
    @Min(0) @Max(Accessory.MAX_STOCK) Integer stock,
    @Min(0) @Max(Accessory.MAX_STOCK) Integer minStock,
    @Size(max = 200) String compatibleWith,
    @DecimalMin("0") @Digits(integer = 8, fraction = 2) BigDecimal price,
    @Size(max = 2000) String description,
    @Size(max = 2000) @Pattern(regexp = "https?://.+") String image) {

  AccessoryRequest {
    stock = stock == null ? Integer.valueOf(0) : stock;
    minStock = minStock == null ? Integer.valueOf(0) : minStock;
  }
}
