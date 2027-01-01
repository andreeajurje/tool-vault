package ro.toolvault.quoting.quote;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface ProjectRepository extends Repository<Project, UUID> {

  /** With the quotes, which would otherwise need one query per project. */
  @Query(
      """
      select p from Project p join fetch p.quote
      where p.ownerId = :ownerId order by p.createdAt desc
      """)
  List<Project> findByOwner(String ownerId);

  Optional<Project> findByIdAndOwnerId(UUID id, String ownerId);

  Project save(Project project);
}
