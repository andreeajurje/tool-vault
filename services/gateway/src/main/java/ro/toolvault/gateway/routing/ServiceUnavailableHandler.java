package ro.toolvault.gateway.routing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import ro.toolvault.shared.error.ApiError;
import ro.toolvault.shared.error.ErrorCodes;

/** Answers when a service is down or too slow. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class ServiceUnavailableHandler {

  private static final Logger LOG = LoggerFactory.getLogger(ServiceUnavailableHandler.class);

  @ExceptionHandler
  ResponseEntity<ApiError> handle(ResourceAccessException exception) {
    LOG.warn("A service can't be reached: {}", exception.getMessage());
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
        .body(new ApiError(ErrorCodes.SERVICE_UNAVAILABLE));
  }
}
