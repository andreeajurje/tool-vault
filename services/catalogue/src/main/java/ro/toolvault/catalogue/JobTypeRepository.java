package ro.toolvault.catalogue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

interface JobTypeRepository extends Repository<JobType, UUID> {

  List<JobType> findByOwnerIdOrderByPosition(String ownerId);

  Optional<JobType> findByOwnerIdAndCode(String ownerId, String code);
}
