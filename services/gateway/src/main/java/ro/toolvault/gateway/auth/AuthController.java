package ro.toolvault.gateway.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ro.toolvault.gateway.GatewayProperties;
import ro.toolvault.shared.error.ApiError;

@Tag(name = "Authentication")
@RestController
class AuthController {

  static final String LOGIN = "/api/auth/login";
  static final String LOGOUT = "/api/auth/logout";
  static final Set<String> PUBLIC_PATHS = Set.of(LOGIN, LOGOUT);

  record LoginRequest(
      @NotBlank @Size(max = 200) String email, @NotBlank @Size(max = 200) String password) {

    @Override
    public String toString() {
      return "LoginRequest[hidden]";
    }
  }

  record CurrentUser(String email) {}

  private final LoginService logins;
  private final LoginRateLimiter limiter;
  private final SessionCookie cookie;
  private final GatewayProperties properties;

  AuthController(
      LoginService logins,
      LoginRateLimiter limiter,
      SessionCookie cookie,
      GatewayProperties properties) {
    this.logins = logins;
    this.limiter = limiter;
    this.cookie = cookie;
    this.properties = properties;
  }

  @Operation(summary = "Log in. Sets the session cookie")
  @PostMapping(LOGIN)
  ResponseEntity<?> login(@Valid @RequestBody LoginRequest login, HttpServletRequest request) {
    String client = request.getRemoteAddr();
    Optional<Duration> wait = limiter.countAttempt(client);
    if (wait.isPresent()) {
      return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
          .header(HttpHeaders.RETRY_AFTER, String.valueOf(wait.get().toSeconds() + 1))
          .body(new ApiError("login.tooManyAttempts"));
    }
    Optional<String> token = logins.login(login.email(), login.password());
    if (token.isEmpty()) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(new ApiError("login.invalidCredentials"));
    }
    limiter.reset(client);
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie.create(token.get()).toString())
        .body(new CurrentUser(properties.user().email()));
  }

  @Operation(summary = "Log out. Deletes the session cookie")
  @PostMapping(LOGOUT)
  ResponseEntity<Void> logout() {
    return ResponseEntity.noContent()
        .header(HttpHeaders.SET_COOKIE, cookie.expired().toString())
        .build();
  }

  @Operation(summary = "The user who is logged in")
  @GetMapping("/api/auth/me")
  CurrentUser currentUser(@AuthenticationPrincipal Jwt token) {
    return new CurrentUser(token.getClaimAsString(LoginService.EMAIL_CLAIM));
  }
}
