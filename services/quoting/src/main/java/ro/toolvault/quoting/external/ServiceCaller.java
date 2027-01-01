package ro.toolvault.quoting.external;

import java.net.URI;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import ro.toolvault.shared.error.ApiException;
import ro.toolvault.shared.error.ErrorCodes;

/** Reads from other services as the user whose request is being handled. */
@Component
class ServiceCaller {

  private static final Logger LOG = LoggerFactory.getLogger(ServiceCaller.class);

  private final RestClient http;

  ServiceCaller(RestClient.Builder http) {
    this.http =
        http.requestInterceptor(
                (request, body, execution) -> {
                  if (SecurityContextHolder.getContext().getAuthentication()
                      instanceof JwtAuthenticationToken user) {
                    request.getHeaders().setBearerAuth(user.getToken().getTokenValue());
                  }
                  return execution.execute(request, body);
                })
            .build();
  }

  /**
   * Returns empty if the service says there is no such record.
   *
   * @throws ApiException with status 503 if the service is down, too slow or answers with an error
   */
  <T> Optional<T> get(URI service, String path, Class<T> type, Object... variables) {
    try {
      return Optional.ofNullable(
          http.get().uri(service + path, variables).retrieve().body(type));
    } catch (HttpClientErrorException.NotFound exception) {
      return Optional.empty();
    } catch (RestClientException exception) {
      LOG.warn("{} didn't answer {}: {}", service, path, exception.getMessage());
      throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, ErrorCodes.SERVICE_UNAVAILABLE);
    }
  }
}
