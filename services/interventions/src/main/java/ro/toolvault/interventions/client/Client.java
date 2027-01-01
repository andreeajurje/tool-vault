package ro.toolvault.interventions.client;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.UUID;
import ro.toolvault.shared.Language;

@Entity
class Client {

  @Id @GeneratedValue private UUID id;
  private String ownerId;
  private Instant createdAt;
  private String name;
  private String phone;
  private String email;
  private String address;

  @Enumerated(EnumType.STRING)
  private Language documentLanguage;

  protected Client() {}

  Client(String ownerId, ClientRequest request) {
    this.ownerId = ownerId;
    this.createdAt = Instant.now();
    update(request);
  }

  void update(ClientRequest request) {
    name = request.name();
    phone = request.phone();
    email = request.email();
    address = request.address();
    documentLanguage = request.documentLanguage();
  }

  ClientResponse toResponse() {
    return new ClientResponse(id, name, phone, email, address, documentLanguage);
  }
}
