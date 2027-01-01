package ro.toolvault.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import jakarta.servlet.http.Cookie;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import ro.toolvault.shared.security.JwtProperties;

/** Runs the whole gateway in front of stubs that stand in for the services. */
@SpringBootTest
@AutoConfigureMockMvc
class GatewayTest {

  private static final String SECRET = "a-secret-that-is-only-for-the-tests";
  private static final String ORIGIN = "http://localhost:4200";
  private static final String COOKIE = "tool-vault-session";
  private static final String TOOLS = "/api/inventory/tools";
  private static final AtomicInteger CLIENTS = new AtomicInteger();

  private record Received(
      String service, String method, String path, String body, String cookie, String authorization) {}

  private static final List<HttpServer> SERVICES = new ArrayList<>();
  private static volatile Received received;

  @Autowired private MockMvcTester mvc;
  @Autowired private JwtDecoder tokens;

  /** Each test is a different client, because login attempts are counted per client address. */
  private String clientAddress;

  @DynamicPropertySource
  static void properties(DynamicPropertyRegistry registry) throws IOException {
    for (String name : List.of("inventory", "catalogue", "quoting", "interventions")) {
      int port = startService(name);
      registry.add("tool-vault.services." + name, () -> "http://127.0.0.1:" + port);
    }
    registry.add("tool-vault.jwt.secret", () -> SECRET);
    registry.add("tool-vault.user.email", () -> "ana@example.com");
    String hash = new BCryptPasswordEncoder(4).encode("right password");
    registry.add("tool-vault.user.password-hash", () -> hash);
  }

  private static int startService(String name) throws IOException {
    HttpServer service =
        HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    service.createContext(
        "/",
        exchange -> {
          if (exchange.getRequestURI().getPath().endsWith("/crash")) {
            exchange.close(); // Ends the connection without an answer
            return;
          }
          var headers = exchange.getRequestHeaders();
          received =
              new Received(
                  name,
                  exchange.getRequestMethod(),
                  exchange.getRequestURI().toString(),
                  new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8),
                  headers.getFirst("Cookie"),
                  headers.getFirst("Authorization"));
          byte[] answer = "{\"code\":\"stock.insufficient\"}".getBytes(StandardCharsets.UTF_8);
          exchange.getResponseHeaders().add("Content-Type", "application/json");
          exchange.sendResponseHeaders(409, answer.length);
          exchange.getResponseBody().write(answer);
          exchange.close();
        });
    service.start();
    SERVICES.add(service);
    return service.getAddress().getPort();
  }

  @AfterAll
  static void stopServices() {
    SERVICES.forEach(service -> service.stop(0));
  }

  @BeforeEach
  void reset() {
    received = null;
    clientAddress = "10.0.0." + CLIENTS.incrementAndGet();
  }

  @Test
  void logsInWithTheRightPassword() {
    var result = login("Ana@example.com", "right password");

    assertThat(result).hasStatusOk();
    assertThat(result).bodyJson().extractingPath("$.email").isEqualTo("ana@example.com");
    assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE))
        .startsWith(COOKIE + "=")
        .contains("HttpOnly", "SameSite=Strict", "Path=/", "Max-Age=3600")
        .doesNotContain("Secure");

    var user = send(HttpMethod.GET, "/api/auth/me", null, null, cookieOf(result));
    assertThat(user).hasStatusOk();
    assertThat(user).bodyJson().extractingPath("$.email").isEqualTo("ana@example.com");
  }

  @Test
  void refusesAWrongPasswordOrEmailWithTheSameError() {
    for (MvcTestResult result :
        List.of(
            login("ana@example.com", "wrong password"),
            login("other@example.com", "right password"))) {
      assertError(result, 401, "login.invalidCredentials");
      assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE)).isNull();
    }
  }

  @Test
  void validatesTheLoginForm() {
    var result = login("ana@example.com", "");
    assertError(result, 400, "validation.failed");
    assertThat(result).bodyJson().extractingPath("$.fields")
        .isEqualTo(List.of(Map.of("field", "password", "code", "required")));
  }

  @Test
  void limitsLoginAttemptsPerClient() {
    for (int attempt = 0; attempt < 5; attempt++) {
      assertThat(login("ana@example.com", "wrong password")).hasStatus(401);
    }
    var blocked = login("ana@example.com", "right password");
    assertError(blocked, 429, "login.tooManyAttempts");
    assertThat(Integer.parseInt(blocked.getResponse().getHeader(HttpHeaders.RETRY_AFTER)))
        .isBetween(1, 60);

    clientAddress = "10.0.1.1";
    assertThat(login("ana@example.com", "right password")).hasStatusOk();
  }

  @Test
  void logoutDeletesTheCookie() {
    var result = send(HttpMethod.POST, "/api/auth/logout", null, ORIGIN, null);
    assertThat(result).hasStatus(204);
    assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE))
        .startsWith(COOKIE + "=;")
        .contains("Max-Age=0");
  }

  @ParameterizedTest
  @ValueSource(strings = {TOOLS, "/api/auth/me", "/api/unknown", "/actuator/env"})
  void refusesRequestsWithoutToken(String path) {
    assertError(send(HttpMethod.GET, path, null, null, null), 401, "auth.required");
    assertThat(received).isNull();
  }

  @Test
  void refusesExpiredAndForgedTokensButStillAllowsLogin() {
    Instant twoHoursAgo = Instant.now().minus(Duration.ofHours(2));
    Cookie expired = new Cookie(COOKIE, token(SECRET, twoHoursAgo));
    Cookie forged = new Cookie(COOKIE, token("another-secret-with-enough-characters", Instant.now()));

    assertError(send(HttpMethod.GET, TOOLS, null, null, expired), 401, "auth.required");
    assertError(send(HttpMethod.GET, TOOLS, null, null, forged), 401, "auth.required");
    assertThat(received).isNull();

    String form = "{\"email\": \"ana@example.com\", \"password\": \"right password\"}";
    assertThat(send(HttpMethod.POST, "/api/auth/login", form, ORIGIN, expired)).hasStatusOk();
  }

  @Test
  void acceptsTokensOnlyFromTheCookie() {
    var result =
        mvc.get()
            .uri(TOOLS)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(SECRET, Instant.now()))
            .exchange();
    assertError(result, 401, "auth.required");
  }

  @Test
  void refusesChangesFromAnotherOrigin() {
    Cookie session = new Cookie(COOKIE, token(SECRET, Instant.now()));
    for (String origin : new String[] {"https://evil.example", "null", null}) {
      var change = send(HttpMethod.POST, TOOLS, "{}", origin, session);
      assertError(change, 403, "origin.notAllowed");
      var login = send(HttpMethod.POST, "/api/auth/login", "{}", origin, null);
      assertError(login, 403, "origin.notAllowed");
    }
    assertThat(received).isNull();
  }

  @Test
  void forwardsRequestsWithTheTokenButWithoutTheCookie() {
    Cookie session = cookieOf(login("ana@example.com", "right password"));

    var result = send(HttpMethod.POST, TOOLS + "?a=1", "{\"name\":\"ș\"}", ORIGIN, session);

    // The answer of the service comes back unchanged
    assertError(result, 409, "stock.insufficient");
    assertThat(received)
        .isEqualTo(
            new Received(
                "inventory",
                "POST",
                TOOLS + "?a=1",
                "{\"name\":\"ș\"}",
                null,
                "Bearer " + session.getValue()));
    assertThat(tokens.decode(session.getValue()).getSubject())
        .isEqualTo("00000000-0000-4000-8000-000000000001");
  }

  @ParameterizedTest
  @ValueSource(strings = {"inventory", "catalogue", "quoting", "interventions"})
  void forwardsEachPathToItsOwnService(String service) {
    String path = "/api/" + service + "/records";
    assertError(send(HttpMethod.GET, path, null, null, null), 401, "auth.required");
    assertThat(received).isNull();

    send(HttpMethod.GET, path, null, null, new Cookie(COOKIE, token(SECRET, Instant.now())));
    assertThat(received.service()).isEqualTo(service);
    assertThat(received.path()).isEqualTo(path);

    send(HttpMethod.GET, "/api/docs/" + service, null, null, null);
    assertThat(received.service()).isEqualTo(service);
    assertThat(received.path()).isEqualTo("/api/docs/" + service);
  }

  @Test
  void saysWhenAServiceCannotBeReached() {
    Cookie session = new Cookie(COOKIE, token(SECRET, Instant.now()));
    var result = send(HttpMethod.GET, "/api/inventory/crash", null, null, session);
    assertError(result, 503, "service.unavailable");
  }

  @Test
  void publishesTheApiDocsWithoutLogin() {
    assertThat(send(HttpMethod.GET, "/api/docs/gateway", null, null, null)).bodyJson()
        .extractingPath("$.paths").asMap()
        .containsKeys("/api/auth/login", "/api/auth/logout", "/api/auth/me");
    send(HttpMethod.GET, "/api/docs/inventory", null, null, null);
    assertThat(received.path()).isEqualTo("/api/docs/inventory");
    assertThat(received.authorization()).isNull();
  }

  private MvcTestResult login(String email, String password) {
    String form = "{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password);
    return send(HttpMethod.POST, "/api/auth/login", form, ORIGIN, null);
  }

  private MvcTestResult send(
      HttpMethod method, String path, String body, String origin, Cookie cookie) {
    var request =
        mvc.method(method)
            .uri(path)
            .with(
                servletRequest -> {
                  servletRequest.setRemoteAddr(clientAddress);
                  return servletRequest;
                });
    if (body != null) {
      request.contentType(MediaType.APPLICATION_JSON).content(body);
    }
    if (origin != null) {
      request.header(HttpHeaders.ORIGIN, origin);
    }
    if (cookie != null) {
      request.cookie(cookie);
    }
    return request.exchange();
  }

  private static Cookie cookieOf(MvcTestResult login) {
    return login.getResponse().getCookie(COOKIE);
  }

  private static void assertError(MvcTestResult result, int status, String code) {
    assertThat(result).hasStatus(status);
    assertThat(result).bodyJson().extractingPath("$.code").isEqualTo(code);
  }

  private static String token(String secret, Instant issuedAt) {
    var encoder = NimbusJwtEncoder.withSecretKey(new JwtProperties(secret).key()).build();
    var claims =
        JwtClaimsSet.builder()
            .issuer(JwtProperties.ISSUER)
            .subject("owner")
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plus(Duration.ofHours(1)))
            .build();
    var header = JwsHeader.with(MacAlgorithm.HS256).build();
    return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }
}
