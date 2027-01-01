package ro.toolvault.quoting.external;

import org.springframework.stereotype.Component;
import ro.toolvault.shared.error.ApiException;

@Component
public class CatalogueClient {

  private final ServiceCaller services;
  private final ServiceAddresses addresses;

  CatalogueClient(ServiceCaller services, ServiceAddresses addresses) {
    this.services = services;
    this.addresses = addresses;
  }

  public JobType jobType(String code) {
    return services
        .get(addresses.catalogue(), "/api/catalogue/job-types/{code}", JobType.class, code)
        .orElseThrow(() -> ApiException.invalidField("jobType", "notFound"));
  }
}
