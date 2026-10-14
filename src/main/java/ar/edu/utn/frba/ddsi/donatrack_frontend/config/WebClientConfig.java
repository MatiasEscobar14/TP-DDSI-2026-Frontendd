package ar.edu.utn.frba.ddsi.donatrack_frontend.config;

import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAuthenticationToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Un WebClient por servicio de backend.
 * Cuando exista el servicio de autenticacion, aca se registra el filtro que agrega
 * el header Authorization (builder.filter(...)).
 */
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient autenticacionWebClient(WebClient.Builder builder,
                                            @Value("${service.autenticacion.url}") String baseUrl) {
        return builder.clone()
                .baseUrl(baseUrl)
                .build();
    }

    @Bean
    public WebClient donacionesWebClient(WebClient.Builder builder,
                                         @Value("${service.donaciones.url}") String baseUrl) {
        return builder.clone()
                .baseUrl(baseUrl + "/donaciones-service")
                .filter(authHeaderFilter())
                .build();
    }

    @Bean
    public WebClient geocodificacionWebClient(WebClient.Builder constructorWebClient,
                                              @Value("${service.geocodificacion.url}") String urlBase) {
        return constructorWebClient.clone()
                .baseUrl(urlBase)
                .defaultHeader(HttpHeaders.USER_AGENT, "DonaTrack/1.0")
                .build();
    }

    private ExchangeFilterFunction authHeaderFilter() {
        return (request, next) -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof UsuarioAuthenticationToken userAuth && userAuth.getPrincipal() != null) {
                String token = userAuth.getPrincipal().getAccessToken();
                if (token != null && !token.isBlank()) {
                    ClientRequest filteredRequest = ClientRequest.from(request)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                            .build();
                    return next.exchange(filteredRequest);
                }
            }
            return next.exchange(request);
        };
    }
}
