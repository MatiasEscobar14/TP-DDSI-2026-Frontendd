package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadisticasDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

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
}