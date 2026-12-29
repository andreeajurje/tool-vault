package ro.toolvault.shared.security;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** The secret that signs login tokens. The gateway and every service must have the same one. */
@Validated
@ConfigurationProperties("tool-vault.jwt")
public record JwtProperties(
    @NotNull @Size(min = 32, message = "JWT_SECRET must have at least 32 characters")
        String secret) {

  /** The issuer in every token. */
  public static final String ISSUER = "tool-vault";

  public SecretKey key() {
    return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
  }

  @Override
  public String toString() {
    return "JwtProperties[secret=hidden]";
  }
}
