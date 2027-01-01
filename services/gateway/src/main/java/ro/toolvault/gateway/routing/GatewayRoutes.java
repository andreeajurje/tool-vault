package ro.toolvault.gateway.routing;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.path;

import java.net.URI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import ro.toolvault.gateway.GatewayProperties;

/** Which requests go to which service. Paths stay the same. */
@Configuration(proxyBeanMethods = false)
class GatewayRoutes {

  @Bean
  RouterFunction<ServerResponse> inventoryRoute(GatewayProperties properties) {
    return routeTo("inventory", properties.services().inventory());
  }

  @Bean
  RouterFunction<ServerResponse> catalogueRoute(GatewayProperties properties) {
    return routeTo("catalogue", properties.services().catalogue());
  }

  @Bean
  RouterFunction<ServerResponse> quotingRoute(GatewayProperties properties) {
    return routeTo("quoting", properties.services().quoting());
  }

  @Bean
  RouterFunction<ServerResponse> interventionsRoute(GatewayProperties properties) {
    return routeTo("interventions", properties.services().interventions());
  }

  private static RouterFunction<ServerResponse> routeTo(String service, URI address) {
    return route(service)
        .route(path("/api/" + service + "/**").or(path("/api/docs/" + service)), http())
        .before(uri(address))
        .before(GatewayRoutes::forwardToken)
        .build();
  }

  /** Services read the token from the Authorization header and never see the cookies. */
  private static ServerRequest forwardToken(ServerRequest request) {
    return ServerRequest.from(request)
        .headers(
            headers -> {
              headers.remove(HttpHeaders.COOKIE);
              headers.remove(HttpHeaders.AUTHORIZATION);
              if (SecurityContextHolder.getContext().getAuthentication()
                  instanceof JwtAuthenticationToken authentication) {
                headers.setBearerAuth(authentication.getToken().getTokenValue());
              }
            })
        .build();
  }
}
