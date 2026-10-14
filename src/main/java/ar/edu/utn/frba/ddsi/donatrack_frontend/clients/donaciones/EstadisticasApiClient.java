package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.ActividadMensualDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadisticasDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
public class EstadisticasApiClient {

    private final WebClient webClient;

    public EstadisticasApiClient(@Qualifier("donacionesWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public EstadisticasDTO obtenerEstadisticas() {
        return webClient.get()
                .uri("/estadisticas")
                .retrieve()
                .bodyToMono(EstadisticasDTO.class)
                .block();
    }

    public List<ActividadMensualDTO> obtenerActividadMensual(int meses) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/estadisticas/actividad-mensual")
                        .queryParam("meses", meses)
                        .build())
                .retrieve()
                .bodyToFlux(ActividadMensualDTO.class)
                .collectList()
                .block();
    }
}