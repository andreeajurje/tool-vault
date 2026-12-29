package ro.toolvault.inventory.accessory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Accessories")
@RestController
@RequestMapping("/api/inventory/accessories")
class AccessoryController {

  private final AccessoryService accessories;

  AccessoryController(AccessoryService accessories) {
    this.accessories = accessories;
  }

  @Operation(summary = "List all accessories, newest first")
  @GetMapping
  List<AccessoryResponse> list(@AuthenticationPrincipal(expression = "subject") String ownerId) {
    return accessories.list(ownerId);
  }

  @GetMapping("/{id}")
  AccessoryResponse get(
      @AuthenticationPrincipal(expression = "subject") String ownerId, @PathVariable UUID id) {
    return accessories.get(ownerId, id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  AccessoryResponse create(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @Valid @RequestBody AccessoryRequest request) {
    return accessories.create(ownerId, request);
  }

  @Operation(summary = "Replace the details of an accessory, except its stock")
  @PutMapping("/{id}")
  AccessoryResponse update(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @PathVariable UUID id,
      @Valid @RequestBody AccessoryRequest request) {
    return accessories.update(ownerId, id, request);
  }

  @Operation(summary = "Add to or take from the stock. Refused if there isn't enough")
  @PostMapping("/{id}/stock-adjustments")
  AccessoryResponse adjustStock(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @PathVariable UUID id,
      @Valid @RequestBody StockAdjustment adjustment) {
    return accessories.adjustStock(ownerId, id, adjustment.change());
  }
}
