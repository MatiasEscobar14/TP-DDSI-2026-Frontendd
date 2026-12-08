package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
@Component
public class EntregasApiClient {
    private final WebClient webClient;

    public EntregasApiClient(@Qualifier("logisticaWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * Obtiene la lista de entregas registradas en el servicio de logística.
     */
    public List<EntregaDTO> obtenerEntregas() {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/entregas")
                        .build())
                .retrieve()
                .bodyToFlux(EntregaDTO.class)
                .collectList()
                .block(java.time.Duration.ofSeconds(10));
    }
}
