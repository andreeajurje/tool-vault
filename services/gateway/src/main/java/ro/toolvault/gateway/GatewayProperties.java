package ro.toolvault.gateway;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.time.Duration;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param allowedOrigins addresses the web app is opened from, such as {@code https://example.com}
 */
@Validated
@ConfigurationProperties("tool-vault")
public record GatewayProperties(
    @NotNull @Valid User user,
    @NotNull @Valid Session session,
    @NotEmpty Set<@NotBlank String> allowedOrigins,
    @NotNull @Valid LoginLimit loginLimit,
    @NotNull @Valid Services services) {

  public record User(
      @NotBlank String id,
      @NotBlank(message = "USER_EMAIL is missing") String email,
      @NotNull
          @Pattern(
              regexp = "\\$2[aby]\\$\\d\\d\\$.{53}",
              message = "USER_PASSWORD_HASH must be the output of the hash-password command")
          String passwordHash) {

    @Override
    public String toString() {
      return "User[hidden]";
    }
  }

  public record Session(@NotNull Duration duration) {}

  public record LoginLimit(@Positive int attempts, @NotNull Duration window) {}

  public record Services(
      @NotNull URI inventory,
      @NotNull URI catalogue,
      @NotNull URI quoting,
      @NotNull URI interventions) {}

  /** Cookies are sent only over HTTPS once the app is available over HTTPS. */
  public boolean secureCookies() {
    return allowedOrigins.stream().anyMatch(origin -> origin.startsWith("https://"));
  }
}
