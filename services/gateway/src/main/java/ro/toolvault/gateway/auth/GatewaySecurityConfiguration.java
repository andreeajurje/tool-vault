package ro.toolvault.gateway.auth;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import ro.toolvault.gateway.GatewayProperties;
import ro.toolvault.shared.security.SecurityErrorHandler;

@Configuration(proxyBeanMethods = false)
class GatewaySecurityConfiguration {

  @Bean
  SecurityFilterChain gatewaySecurity(
      HttpSecurity http,
      GatewayProperties properties,
      SessionCookie cookie,
      SecurityErrorHandler errors)
      throws Exception {
    return http.csrf(csrf -> csrf.disable()) // Replaced by OriginFilter and the SameSite cookie
        .logout(logout -> logout.disable()) // AuthController does it
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            requests ->
                requests
                    .dispatcherTypeMatchers(DispatcherType.ERROR)
                    .permitAll()
                    .requestMatchers(AuthController.LOGIN, AuthController.LOGOUT)
                    .permitAll()
                    .requestMatchers(
                        "/actuator/health", "/api/docs", "/api/docs/**", "/api/swagger-ui/**")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .addFilterBefore(
            new OriginFilter(properties.allowedOrigins(), errors),
            BearerTokenAuthenticationFilter.class)
        .oauth2ResourceServer(
            server ->
                server
                    .jwt(jwt -> {})
                    .bearerTokenResolver(cookie)
                    .authenticationEntryPoint(errors))
        .exceptionHandling(
            handling -> handling.authenticationEntryPoint(errors).accessDeniedHandler(errors))
        .build();
  }
}
