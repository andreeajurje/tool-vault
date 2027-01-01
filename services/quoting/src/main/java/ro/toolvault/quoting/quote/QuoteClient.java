package ro.toolvault.quoting.quote;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.UUID;
import ro.toolvault.quoting.external.InterventionsClient.ClientDetails;

/** The client as they were when the quote was last saved. */
@Embeddable
record QuoteClient(
    @Column(name = "client_id") UUID id,
    @Column(name = "client_name") String name,
    @Column(name = "client_phone") String phone,
    @Column(name = "client_email") String email,
    @Column(name = "client_address") String address) {

  static QuoteClient of(ClientDetails client) {
    return new QuoteClient(
        client.id(), client.name(), client.phone(), client.email(), client.address());
  }
}
