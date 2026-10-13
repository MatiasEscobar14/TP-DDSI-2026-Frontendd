package ar.edu.utn.frba.ddsi.donatrack_frontend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Un WebClient por servicio de backend.
 * Cuando exista el servicio de autenticacion, aca se registra el filtro que agrega
 * el header Authorization (builder.filter(...)).
 */
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient donacionesWebClient(WebClient.Builder builder,
                                         @Value("${service.donaciones.url}") String baseUrl) {
        return builder.clone()
                .baseUrl(baseUrl + "/donaciones-service")
                .build();
    }

    @Bean
    public WebClient notificacionesWebClient(WebClient.Builder builder,
                                             @Value("${service.notificaciones.url}") String baseUrl) {
        return builder.clone()
                .baseUrl(baseUrl + "/notificaciones-service")
                .build();
    }
}