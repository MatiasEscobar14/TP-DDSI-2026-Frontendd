package ar.edu.utn.frba.ddsi.donatrack_frontend.config;

import ar.edu.utn.frba.ddsi.donatrack_frontend.security.AccessTokenFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Un WebClient por servicio de backend. Los que llaman a servicios protegidos usan
 * AccessTokenFilter, que manda el token del usuario logueado y lo renueva si venció.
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
                                         @Value("${service.donaciones.url}") String baseUrl,
                                         AccessTokenFilter accessTokenFilter) {
        return builder.clone()
                .baseUrl(baseUrl + "/donaciones-service")
                .filter(accessTokenFilter)
                .build();
    }
    @Bean
    public WebClient logisticaWebClient(WebClient.Builder builder,
                                        @Value("${service.logistica.url}") String baseUrl,
                                        AccessTokenFilter accessTokenFilter) {
        return builder.clone()
                .baseUrl(baseUrl + "/logistica-service")
                .filter(accessTokenFilter)
                .build();
    }

    // Servicio externo: va sin AccessTokenFilter para no mandarle el token del usuario
    @Bean
    public WebClient geocodificacionWebClient(WebClient.Builder constructorWebClient,
                                              @Value("${service.geocodificacion.url}") String urlBase) {
        return constructorWebClient.clone()
                .baseUrl(urlBase)
                .defaultHeader(HttpHeaders.USER_AGENT, "DonaTrack/1.0")
                .build();
    }

    @Bean
    public WebClient notificacionesWebClient(WebClient.Builder builder,
                                             @Value("${service.notificaciones.url}") String baseUrl,
                                             AccessTokenFilter accessTokenFilter) {
        return builder.clone()
                .baseUrl(baseUrl)
                .filter(accessTokenFilter)
                .build();
    }

    @Bean
    public WebClient incentivosWebClient(WebClient.Builder builder,
                                         @Value("${service.incentivos.url}") String baseUrl, AccessTokenFilter accessTokenFilter) {
        return builder.clone()
                .baseUrl(baseUrl + "/api/incentivos")
                .filter(accessTokenFilter)
                .build();
    }
}
