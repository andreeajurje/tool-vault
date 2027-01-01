package ro.toolvault.quoting.quote;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface QuoteRepository extends Repository<Quote, UUID> {

  List<Quote> findByOwnerIdOrderByCreatedAtDesc(String ownerId);

  Optional<Quote> findByIdAndOwnerId(UUID id, String ownerId);

  /** Locks the row, so a quote can't be edited while it is accepted, or accepted twice. */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select q from Quote q where q.id = :id and q.ownerId = :ownerId")
  Optional<Quote> findForUpdate(UUID id, String ownerId);

  Quote save(Quote quote);
}
