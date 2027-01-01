package ro.toolvault.interventions.client;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

interface ClientRepository extends Repository<Client, UUID> {

  List<Client> findByOwnerIdOrderByNameAscCreatedAtAsc(String ownerId);

  Optional<Client> findByIdAndOwnerId(UUID id, String ownerId);

  Client save(Client client);
}
