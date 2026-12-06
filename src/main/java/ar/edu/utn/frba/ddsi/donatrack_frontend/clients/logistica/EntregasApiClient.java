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
        String jsonResponse = webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/entregas").build())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        System.out.println(">>> JSON CRUDO DE ENTREGAS: " + jsonResponse);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/entregas").build())
                .retrieve()
                .bodyToFlux(EntregaDTO.class)
                .collectList()
                .block();
    }
    public void asignarCamion(String idEntrega, String idCamion) {
        webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/entregas/{idEntrega}/camion/{idCamion}") // Ajustá la ruta según tu backend
                        .build(idEntrega, idCamion))
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
