package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.notificaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.notificaciones.NotificacionDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
public class NotificacionesApiClient {

    private final WebClient webClient;

    public NotificacionesApiClient(@Qualifier("notificacionesWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public List<NotificacionDTO> obtener(String contacto) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/notificaciones")
                        .queryParam("contacto", contacto)
                        .build())
                .retrieve()
                .bodyToFlux(NotificacionDTO.class)
                .collectList()
                .block();
    }

    public NotificacionDTO obtenerPorId(Long id) {
        return webClient.get()
                .uri("/notificaciones/{id}", id)
                .retrieve()
                .bodyToMono(NotificacionDTO.class)
                .block();
    }
}