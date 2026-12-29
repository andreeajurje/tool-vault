package ro.toolvault.inventory.tool;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface ToolRepository extends Repository<Tool, UUID> {

  List<Tool> findByOwnerIdOrderByCreatedAtDesc(String ownerId);

  Optional<Tool> findByIdAndOwnerId(UUID id, String ownerId);

  /** Locks the row, so an edit and a maintenance change at the same time don't undo each other. */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select t from Tool t where t.id = :id and t.ownerId = :ownerId")
  Optional<Tool> findForUpdate(UUID id, String ownerId);

  Tool save(Tool tool);
}
