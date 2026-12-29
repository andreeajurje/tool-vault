package ro.toolvault.gateway.auth;

import java.time.Instant;
import java.util.Optional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;
import ro.toolvault.gateway.GatewayProperties;
import ro.toolvault.shared.security.JwtProperties;

/** Checks the password and creates tokens. */
@Service
class LoginService {

  static final String EMAIL_CLAIM = "email";

  private final GatewayProperties properties;
  private final JwtEncoder tokens;
  private final PasswordEncoder passwords = new BCryptPasswordEncoder();

  LoginService(GatewayProperties properties, JwtProperties jwt) {
    this.properties = properties;
    this.tokens = NimbusJwtEncoder.withSecretKey(jwt.key()).algorithm(MacAlgorithm.HS256).build();
  }

  /** Returns a token, or empty if the email or the password is wrong. */
  Optional<String> login(String email, String password) {
    // Always checks the password, so the response time doesn't show whether the email is right
    boolean passwordMatches = passwords.matches(password, properties.user().passwordHash());
    if (!passwordMatches || !properties.user().email().equalsIgnoreCase(email.trim())) {
      return Optional.empty();
    }
    return Optional.of(createToken());
  }

  private String createToken() {
    Instant now = Instant.now();
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .issuer(JwtProperties.ISSUER)
            .subject(properties.user().id())
            .claim(EMAIL_CLAIM, properties.user().email())
            .issuedAt(now)
            .expiresAt(now.plus(properties.session().duration()))
            .build();
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
    return tokens.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }
}
