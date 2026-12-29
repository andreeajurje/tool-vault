package ro.toolvault.inventory.accessory;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface AccessoryRepository extends Repository<Accessory, UUID> {

  List<Accessory> findByOwnerIdOrderByCreatedAtDesc(String ownerId);

  Optional<Accessory> findByIdAndOwnerId(UUID id, String ownerId);

  /** Locks the row, so two stock changes at the same time happen one after the other. */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select a from Accessory a where a.id = :id and a.ownerId = :ownerId")
  Optional<Accessory> findForUpdate(UUID id, String ownerId);

  Accessory save(Accessory accessory);
}
