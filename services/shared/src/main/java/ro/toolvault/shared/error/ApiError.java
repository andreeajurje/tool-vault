package ro.toolvault.shared.error;

import java.util.List;

/**
 * The body of every error response. The web app turns the codes into text, so there are no sentences
 * here.
 *
 * @param fields the invalid fields, empty when the error isn't about the input
 */
public record ApiError(String code, List<Field> fields) {

  /**
   * @param field path in the request body, such as {@code compatibleAccessories[0].name}
   * @param code what is wrong with it, such as {@code required}
   */
  public record Field(String field, String code) {}

  public ApiError(String code) {
    this(code, List.of());
  }
}
