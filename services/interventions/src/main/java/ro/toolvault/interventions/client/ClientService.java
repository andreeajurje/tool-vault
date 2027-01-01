package ro.toolvault.interventions.client;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.toolvault.shared.error.ApiException;

@Service
@Transactional
class ClientService {

  private final ClientRepository clients;

  ClientService(ClientRepository clients) {
    this.clients = clients;
  }

  @Transactional(readOnly = true)
  public List<ClientResponse> list(String ownerId) {
    return clients.findByOwnerIdOrderByNameAscCreatedAtAsc(ownerId).stream()
        .map(Client::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public ClientResponse get(String ownerId, UUID id) {
    return find(ownerId, id).toResponse();
  }

  public ClientResponse create(String ownerId, ClientRequest request) {
    return clients.save(new Client(ownerId, request)).toResponse();
  }

  public ClientResponse update(String ownerId, UUID id, ClientRequest request) {
    Client client = find(ownerId, id);
    client.update(request);
    return client.toResponse();
  }

  private Client find(String ownerId, UUID id) {
    return clients
        .findByIdAndOwnerId(id, ownerId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "client.notFound"));
  }
}
