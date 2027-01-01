package ro.toolvault.interventions.client;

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

@Tag(name = "Clients")
@RestController
@RequestMapping("/api/interventions/clients")
class ClientController {

  private final ClientService clients;

  ClientController(ClientService clients) {
    this.clients = clients;
  }

  @Operation(summary = "List all clients by name")
  @GetMapping
  List<ClientResponse> list(@AuthenticationPrincipal(expression = "subject") String ownerId) {
    return clients.list(ownerId);
  }

  @GetMapping("/{id}")
  ClientResponse get(
      @AuthenticationPrincipal(expression = "subject") String ownerId, @PathVariable UUID id) {
    return clients.get(ownerId, id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  ClientResponse create(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @Valid @RequestBody ClientRequest request) {
    return clients.create(ownerId, request);
  }

  @Operation(summary = "Replace the details of a client. Accepted quotes keep the old ones")
  @PutMapping("/{id}")
  ClientResponse update(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @PathVariable UUID id,
      @Valid @RequestBody ClientRequest request) {
    return clients.update(ownerId, id, request);
  }
}
