package ar.edu.utn.frba.ddsi.donatrack_frontend.config;

import ar.edu.utn.frba.ddsi.donatrack_frontend.security.AccessTokenFilter;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.ClientIpForwardingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Un WebClient por servicio de backend. Todos los internos usan ClientIpForwardingFilter, que
 * manda la IP del cliente original en X-Forwarded-For. Los que llaman a servicios protegidos
 * usan además AccessTokenFilter, que manda el token del usuario logueado y lo renueva si venció.
 * ClientIpForwardingFilter va antes que AccessTokenFilter: así lee la IP una sola vez, en el hilo
 * del request, y el header queda también en el reintento que AccessTokenFilter hace tras el refresh.
 */
@Configuration
public class WebClientConfig {

    // Las fotos llegan enteras en memoria: donaciones y logística aceptan hasta 5 MB por foto
    private static final int TAMANO_MAXIMO_RESPUESTA_CON_FOTOS = 6 * 1024 * 1024;

    @Bean
    public WebClient autenticacionWebClient(WebClient.Builder builder,
                                            @Value("${service.autenticacion.url}") String baseUrl,
                                            ClientIpForwardingFilter clientIpForwardingFilter) {
        return builder.clone()
                .baseUrl(baseUrl)
                .filter(clientIpForwardingFilter)
                .build();
    }

    @Bean
    public WebClient donacionesWebClient(WebClient.Builder builder,
                                         @Value("${service.donaciones.url}") String baseUrl,
                                         ClientIpForwardingFilter clientIpForwardingFilter,
                                         AccessTokenFilter accessTokenFilter) {
        return builder.clone()
                .baseUrl(baseUrl + "/donaciones-service")
                .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(TAMANO_MAXIMO_RESPUESTA_CON_FOTOS))
                .filter(clientIpForwardingFilter)
                .filter(accessTokenFilter)
                .build();
    }
    @Bean
    public WebClient logisticaWebClient(WebClient.Builder builder,
                                        @Value("${service.logistica.url}") String baseUrl,
                                        ClientIpForwardingFilter clientIpForwardingFilter,
                                        AccessTokenFilter accessTokenFilter) {
        return builder.clone()
                .baseUrl(baseUrl + "/logistica-service")
                .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(TAMANO_MAXIMO_RESPUESTA_CON_FOTOS))
                .filter(clientIpForwardingFilter)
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
                                             ClientIpForwardingFilter clientIpForwardingFilter,
                                             AccessTokenFilter accessTokenFilter) {
        return builder.clone()
                .baseUrl(baseUrl)
                .filter(clientIpForwardingFilter)
                .filter(accessTokenFilter)
                .build();
    }

    @Bean
    public WebClient incentivosWebClient(
            WebClient.Builder builder,
            @Value("${service.incentivos.url}") String baseUrl,
            ClientIpForwardingFilter clientIpForwardingFilter,
            AccessTokenFilter accessTokenFilter) {

        return builder.clone()
                .baseUrl(baseUrl + "/api/incentivos")
                .filter(clientIpForwardingFilter)
                .filter(accessTokenFilter)
                .build();
    }
}
