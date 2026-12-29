package ro.toolvault.shared.error;

import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DatabindException;

/** Turns every exception into an {@link ApiError}. */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

  private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);
  private static final String INVALID_FORMAT = "invalidFormat";

  @ExceptionHandler
  ResponseEntity<ApiError> handle(ApiException exception) {
    return ResponseEntity.status(exception.status()).body(exception.error());
  }

  @ExceptionHandler
  ResponseEntity<ApiError> handle(Exception exception) throws Exception {
    // Spring Security answers these itself
    if (exception instanceof AuthenticationException || exception instanceof AccessDeniedException) {
      throw exception;
    }
    LOG.error("Unexpected error", exception);
    return ResponseEntity.internalServerError().body(new ApiError(ErrorCodes.INTERNAL_ERROR));
  }

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException exception,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return invalid(
        exception.getFieldErrors().stream()
            .map(error -> new ApiError.Field(error.getField(), codeOf(error.getCode())))
            .distinct()
            .toList());
  }

  @Override
  protected ResponseEntity<Object> handleHttpMessageNotReadable(
      HttpMessageNotReadableException exception,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    // Valid JSON with a wrong value, such as text in a number field, has the path of that field
    if (exception.getCause() instanceof DatabindException cause && !cause.getPath().isEmpty()) {
      return invalid(List.of(new ApiError.Field(pathOf(cause), INVALID_FORMAT)));
    }
    return super.handleHttpMessageNotReadable(exception, headers, status, request);
  }

  @Override
  protected ResponseEntity<Object> handleTypeMismatch(
      TypeMismatchException exception,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    String name =
        exception instanceof MethodArgumentTypeMismatchException argument
            ? argument.getName()
            : exception.getPropertyName();
    return invalid(List.of(new ApiError.Field(name, INVALID_FORMAT)));
  }

  @Override
  protected ResponseEntity<Object> handleExceptionInternal(
      Exception exception,
      Object body,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    if (status.is5xxServerError()) {
      LOG.error("Unexpected error", exception);
    }
    return ResponseEntity.status(status)
        .headers(headers)
        .body(new ApiError(ErrorCodes.forStatus(status)));
  }

  private static ResponseEntity<Object> invalid(List<ApiError.Field> fields) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(new ApiError(ErrorCodes.VALIDATION_FAILED, fields));
  }

  private static String codeOf(String constraint) {
    return switch (constraint) {
      case "NotNull", "NotBlank" -> "required";
      case "Size" -> "tooLong";
      case "Min", "DecimalMin" -> "tooSmall";
      case "Max", "DecimalMax" -> "tooLarge";
      default -> INVALID_FORMAT;
    };
  }

  private static String pathOf(DatabindException exception) {
    return exception.getPath().stream()
        .map(ApiExceptionHandler::segmentOf)
        .collect(Collectors.joining())
        .replaceFirst("^\\.", "");
  }

  private static String segmentOf(JacksonException.Reference reference) {
    return reference.getPropertyName() == null
        ? "[" + reference.getIndex() + "]"
        : "." + reference.getPropertyName();
  }
}
