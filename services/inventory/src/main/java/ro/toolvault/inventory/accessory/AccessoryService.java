package ro.toolvault.inventory.accessory;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.toolvault.shared.error.ApiException;

@Service
@Transactional
class AccessoryService {

  private final AccessoryRepository accessories;

  AccessoryService(AccessoryRepository accessories) {
    this.accessories = accessories;
  }

  @Transactional(readOnly = true)
  public List<AccessoryResponse> list(String ownerId) {
    return accessories.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
        .map(Accessory::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public AccessoryResponse get(String ownerId, UUID id) {
    return accessories
        .findByIdAndOwnerId(id, ownerId)
        .orElseThrow(AccessoryService::notFound)
        .toResponse();
  }

  public AccessoryResponse create(String ownerId, AccessoryRequest request) {
    return accessories.save(new Accessory(ownerId, request)).toResponse();
  }

  public AccessoryResponse update(String ownerId, UUID id, AccessoryRequest request) {
    Accessory accessory = findForUpdate(ownerId, id);
    accessory.update(request);
    return accessory.toResponse();
  }

  public AccessoryResponse adjustStock(String ownerId, UUID id, int change) {
    Accessory accessory = findForUpdate(ownerId, id);
    accessory.adjustStock(change);
    return accessory.toResponse();
  }

  private Accessory findForUpdate(String ownerId, UUID id) {
    return accessories.findForUpdate(id, ownerId).orElseThrow(AccessoryService::notFound);
  }

  private static ApiException notFound() {
    return new ApiException(HttpStatus.NOT_FOUND, "accessory.notFound");
  }
}
