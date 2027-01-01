package ro.toolvault.quoting.external;

import java.util.UUID;
import org.springframework.stereotype.Component;
import ro.toolvault.shared.Language;
import ro.toolvault.shared.error.ApiException;

@Component
public class InterventionsClient {

  /** A client record as the interventions service returns it. */
  public record ClientDetails(
      UUID id,
      String name,
      String phone,
      String email,
      String address,
      Language documentLanguage) {}

  private final ServiceCaller services;
  private final ServiceAddresses addresses;

  InterventionsClient(ServiceCaller services, ServiceAddresses addresses) {
    this.services = services;
    this.addresses = addresses;
  }

  public ClientDetails client(UUID id) {
    return services
        .get(addresses.interventions(), "/api/interventions/clients/{id}", ClientDetails.class, id)
        .orElseThrow(() -> ApiException.invalidField("clientId", "notFound"));
  }
}
