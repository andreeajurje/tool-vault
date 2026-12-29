package ro.toolvault.inventory.accessory;

import java.math.BigDecimal;
import java.util.UUID;

record AccessoryResponse(
    UUID id,
    String brand,
    String name,
    String code,
    String category,
    int stock,
    int minStock,
    String compatibleWith,
    BigDecimal price,
    String description,
    String image) {}
