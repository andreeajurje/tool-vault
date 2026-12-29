package ro.toolvault.gateway.routing;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.path;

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
    return route("inventory")
        .route(path("/api/inventory/**").or(path("/api/docs/inventory")), http())
        .before(uri(properties.services().inventory()))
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
