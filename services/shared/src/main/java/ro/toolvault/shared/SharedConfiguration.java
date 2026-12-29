package ro.toolvault.shared;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import ro.toolvault.shared.error.ApiExceptionHandler;
import ro.toolvault.shared.security.JwtProperties;
import ro.toolvault.shared.security.SecurityErrorHandler;
import tools.jackson.databind.DeserializationFeature;

/** What the gateway and every service have in common. Each application imports it. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtProperties.class)
@Import({ApiExceptionHandler.class, SecurityErrorHandler.class})
public class SharedConfiguration {

  /** Checks the signature, the expiry time and the issuer. */
  @Bean
  JwtDecoder jwtDecoder(JwtProperties properties) {
    NimbusJwtDecoder decoder =
        NimbusJwtDecoder.withSecretKey(properties.key()).macAlgorithm(MacAlgorithm.HS256).build();
    decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(JwtProperties.ISSUER));
    return decoder;
  }

  /** By default Jackson would turn a stock of 1.5 into 1 instead of refusing it. */
  @Bean
  JsonMapperBuilderCustomizer refuseFractionsForWholeNumbers() {
    return json -> json.disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT);
  }

  @Bean
  OpenAPI openApi(@Value("${spring.application.name}") String name) {
    return new OpenAPI()
        .info(new Info().title("Tool Vault: " + name).version("1"))
        // Without this, services would publish their internal address
        .servers(List.of(new Server().url("/")));
  }
}
