package ro.toolvault.inventory.accessory;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import ro.toolvault.shared.error.ApiException;

@Entity
class Accessory {

  static final int MAX_STOCK = 1_000_000;

  @Id @GeneratedValue private UUID id;
  private String ownerId;
  private Instant createdAt;
  private String brand;
  private String name;
  private String code;
  private String category;
  private int stock;
  private int minStock;
  private String compatibleWith;
  private BigDecimal price;
  private String description;
  private String image;

  protected Accessory() {}

  Accessory(String ownerId, AccessoryRequest request) {
    this.ownerId = ownerId;
    this.createdAt = Instant.now();
    this.stock = request.stock();
    update(request);
  }

  void update(AccessoryRequest request) {
    brand = request.brand();
    name = request.name();
    code = request.code();
    category = request.category();
    minStock = request.minStock();
    compatibleWith = request.compatibleWith();
    price = request.price();
    description = request.description();
    image = request.image();
  }

  /** Refuses a change that would take more than there is, instead of stopping at zero. */
  void adjustStock(int change) {
    int newStock = stock + change;
    if (newStock < 0) {
      throw new ApiException(HttpStatus.CONFLICT, "stock.insufficient");
    }
    if (newStock > MAX_STOCK) {
      throw new ApiException(HttpStatus.CONFLICT, "stock.tooLarge");
    }
    stock = newStock;
  }

  AccessoryResponse toResponse() {
    return new AccessoryResponse(
        id,
        brand,
        name,
        code,
        category,
        stock,
        minStock,
        compatibleWith,
        price,
        description,
        image);
  }
}
