package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;


@Service
public class CamionesApiClient {
    private final WebClient webClient;

    public CamionesApiClient(@Qualifier("logisticaWebClient") WebClient webClient){
        this.webClient = webClient;
    }

    public List<CamionDTO> obtenerCamiones() {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/camiones")
                        .build())
                .retrieve()
                .bodyToFlux(CamionDTO.class)
                .collectList()
                .block();
    }
    public void crearCamion(CamionCreateDTO camionDTO) {
        webClient.post()
                .uri("/camiones")
                .bodyValue(camionDTO)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
    public void eliminarCamion(String patente) {
        webClient.post()
                .uri("/camiones/eliminar/{patente}", patente)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
