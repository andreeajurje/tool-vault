package ro.toolvault.gateway.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;
import ro.toolvault.shared.security.SecurityErrorHandler;

/**
 * Protects against cross-site request forgery: requests that change data must come from the web app.
 * Browsers always send the Origin header with them, so a request without one is refused too.
 */
class OriginFilter extends OncePerRequestFilter {

  private static final Set<String> READ_ONLY_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

  private final Set<String> allowedOrigins;
  private final SecurityErrorHandler errors;

  OriginFilter(Set<String> allowedOrigins, SecurityErrorHandler errors) {
    this.allowedOrigins = allowedOrigins;
    this.errors = errors;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String origin = request.getHeader(HttpHeaders.ORIGIN);
    if (READ_ONLY_METHODS.contains(request.getMethod())
        || (origin != null && allowedOrigins.contains(origin))) {
      chain.doFilter(request, response);
    } else {
      errors.write(response, HttpStatus.FORBIDDEN, "origin.notAllowed");
    }
  }
}
