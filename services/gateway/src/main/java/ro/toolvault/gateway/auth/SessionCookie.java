package ro.toolvault.gateway.auth;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;
import ro.toolvault.gateway.GatewayProperties;

/** The cookie with the login token. The gateway accepts tokens from nowhere else. */
@Component
class SessionCookie implements BearerTokenResolver {

  static final String NAME = "tool-vault-session";

  private final GatewayProperties properties;

  SessionCookie(GatewayProperties properties) {
    this.properties = properties;
  }

  @Override
  public String resolve(HttpServletRequest request) {
    // An old cookie must not stop the user from logging in again, or from logging out
    if (AuthController.PUBLIC_PATHS.contains(request.getRequestURI())) {
      return null;
    }
    var cookie = WebUtils.getCookie(request, NAME);
    return cookie == null || cookie.getValue().isBlank() ? null : cookie.getValue();
  }

  ResponseCookie create(String token) {
    return build(token, properties.session().duration());
  }

  /** Makes the browser delete the cookie. */
  ResponseCookie expired() {
    return build("", Duration.ZERO);
  }

  private ResponseCookie build(String value, Duration maxAge) {
    return ResponseCookie.from(NAME, value)
        .httpOnly(true)
        .sameSite("Strict")
        .secure(properties.secureCookies())
        .path("/")
        .maxAge(maxAge)
        .build();
  }
}
