package ro.toolvault.gateway.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;
import ro.toolvault.gateway.GatewayProperties;

/**
 * Allows a few login attempts per client address in each time window. It counts in memory, so it
 * works for one gateway instance only.
 */
@Component
class LoginRateLimiter {

  private record Window(Instant end, int attempts) {}

  private final GatewayProperties.LoginLimit limit;
  private final Clock clock = Clock.systemUTC();
  private final Map<String, Window> windows = new HashMap<>();

  LoginRateLimiter(GatewayProperties properties) {
    this.limit = properties.loginLimit();
  }

  /**
   * Counts an attempt before the password is checked, so parallel attempts can't pass the limit.
   *
   * @return how long to wait if there were too many attempts, otherwise empty
   */
  synchronized Optional<Duration> countAttempt(String client) {
    Instant now = clock.instant();
    windows.values().removeIf(window -> !window.end().isAfter(now));
    Window window = windows.getOrDefault(client, new Window(now.plus(limit.window()), 0));
    if (window.attempts() >= limit.attempts()) {
      return Optional.of(Duration.between(now, window.end()));
    }
    windows.put(client, new Window(window.end(), window.attempts() + 1));
    return Optional.empty();
  }

  synchronized void reset(String client) {
    windows.remove(client);
  }
}
