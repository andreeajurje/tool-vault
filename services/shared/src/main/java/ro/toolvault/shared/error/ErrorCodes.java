package ro.toolvault.shared.error;

import org.springframework.http.HttpStatusCode;

/** Codes that any service can return. Codes of one feature are next to that feature. */
public final class ErrorCodes {

  public static final String VALIDATION_FAILED = "validation.failed";
  public static final String MALFORMED_REQUEST = "request.malformed";
  public static final String AUTHENTICATION_REQUIRED = "auth.required";
  public static final String ACCESS_DENIED = "auth.forbidden";
  public static final String SERVICE_UNAVAILABLE = "service.unavailable";
  public static final String INTERNAL_ERROR = "internal.error";

  private ErrorCodes() {}

  /** The code for errors that Spring raises itself, such as an unknown path. */
  static String forStatus(HttpStatusCode status) {
    return switch (status.value()) {
      case 404 -> "request.notFound";
      case 405 -> "request.methodNotAllowed";
      case 406 -> "request.notAcceptable";
      case 415 -> "request.unsupportedMediaType";
      default -> status.is5xxServerError() ? INTERNAL_ERROR : MALFORMED_REQUEST;
    };
  }
}
