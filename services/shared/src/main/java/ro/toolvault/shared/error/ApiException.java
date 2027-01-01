package ro.toolvault.shared.error;

import java.util.List;
import org.springframework.http.HttpStatus;

/** Thrown by application code to answer with a specific error code. */
public class ApiException extends RuntimeException {

  private final HttpStatus status;
  private final ApiError error;

  public ApiException(HttpStatus status, String code) {
    this(status, new ApiError(code));
  }

  private ApiException(HttpStatus status, ApiError error) {
    super(error.toString());
    this.status = status;
    this.error = error;
  }

  /** For rules that annotations can't express, such as comparing two fields. */
  public static ApiException invalidField(String field, String code) {
    return invalidFields(List.of(new ApiError.Field(field, code)));
  }

  public static ApiException invalidFields(List<ApiError.Field> fields) {
    return new ApiException(
        HttpStatus.BAD_REQUEST, new ApiError(ErrorCodes.VALIDATION_FAILED, fields));
  }

  public HttpStatus status() {
    return status;
  }

  public ApiError error() {
    return error;
  }
}
