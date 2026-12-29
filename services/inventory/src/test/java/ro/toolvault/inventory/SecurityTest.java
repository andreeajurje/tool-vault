package ro.toolvault.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class SecurityTest extends InventoryTest {

  @Test
  void refusesRequestsWithoutToken() {
    assertRefused(null);
  }

  @Test
  void refusesExpiredTokens() {
    assertRefused(token(OWNER, SECRET, Instant.now().minus(Duration.ofHours(2))));
  }

  @Test
  void refusesTokensSignedWithAnotherSecret() {
    assertRefused(token(OWNER, "another-secret-with-enough-characters", Instant.now()));
  }

  @Test
  void healthNeedsNoToken() {
    assertThat(mvc.get().uri("/actuator/health")).hasStatusOk();
  }

  private void assertRefused(String token) {
    var result = send(HttpMethod.GET, "/tools", null, token);
    assertThat(result).hasStatus(401);
    assertThat(result).bodyJson().extractingPath("$.code").isEqualTo("auth.required");
  }
}
