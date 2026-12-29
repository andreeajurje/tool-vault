package ro.toolvault.shared.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security for the services behind the gateway: each one verifies the token the gateway forwards.
 * The gateway has its own rules and doesn't import this.
 */
@Configuration(proxyBeanMethods = false)
public class ServiceSecurityConfiguration {

  @Bean
  SecurityFilterChain serviceSecurity(HttpSecurity http, SecurityErrorHandler errors)
      throws Exception {
    return http.csrf(csrf -> csrf.disable()) // The token is in a header, which other sites can't set
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            requests ->
                requests
                    .dispatcherTypeMatchers(DispatcherType.ERROR)
                    .permitAll()
                    .requestMatchers("/actuator/health", "/api/docs/**")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .oauth2ResourceServer(
            server -> server.jwt(jwt -> {}).authenticationEntryPoint(errors))
        .exceptionHandling(
            handling -> handling.authenticationEntryPoint(errors).accessDeniedHandler(errors))
        .build();
  }
}
