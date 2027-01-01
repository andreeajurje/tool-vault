package ro.toolvault.testing;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ro.toolvault.shared.security.JwtProperties;

/** Base of the tests that run a whole service with a real database and real tokens. */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "tool-vault.jwt.secret=" + ServiceTest.SECRET)
public abstract class ServiceTest {

  protected static final String SECRET = "a-secret-that-is-only-for-the-tests";
  protected static final String OWNER = "00000000-0000-4000-8000-000000000001";

  /** Shared by all test classes and removed by Testcontainers at the end. */
  @ServiceConnection
  protected static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18-alpine");

  static {
    POSTGRES.start();
  }

  @Autowired protected MockMvcTester mvc;

  private final String basePath;

  /**
   * @param basePath where the API of the service starts, such as {@code /api/inventory}
   */
  protected ServiceTest(String basePath) {
    this.basePath = basePath;
  }

  protected MvcTestResult get(String path) {
    return send(HttpMethod.GET, path, null, token(OWNER));
  }

  protected MvcTestResult post(String path, String body) {
    return send(HttpMethod.POST, path, body, token(OWNER));
  }

  protected MvcTestResult put(String path, String body) {
    return send(HttpMethod.PUT, path, body, token(OWNER));
  }

  protected MvcTestResult send(HttpMethod method, String path, String body, String token) {
    var request = mvc.method(method).uri(basePath + path);
    if (token != null) {
      request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
    if (body != null) {
      request.contentType(MediaType.APPLICATION_JSON).content(body);
    }
    return request.exchange();
  }

  protected static void assertInvalid(MvcTestResult result, String field, String code) {
    assertThat(result).hasStatus(400);
    assertThat(result).bodyJson().isLenientlyEqualTo(
        """
        {"code": "validation.failed", "fields": [{"field": "%s", "code": "%s"}]}
        """
            .formatted(field, code));
  }

  /** Reads the id of a record that was just created. */
  protected static String idOf(MvcTestResult result) throws Exception {
    return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
  }

  protected static String token(String ownerId) {
    return token(ownerId, SECRET, Instant.now());
  }

  protected static String token(String ownerId, String secret, Instant issuedAt) {
    var encoder = NimbusJwtEncoder.withSecretKey(new JwtProperties(secret).key()).build();
    var claims =
        JwtClaimsSet.builder()
            .issuer(JwtProperties.ISSUER)
            .subject(ownerId)
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plus(Duration.ofHours(1)))
            .build();
    var header = JwsHeader.with(MacAlgorithm.HS256).build();
    return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }
}
