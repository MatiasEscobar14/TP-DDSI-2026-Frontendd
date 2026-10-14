package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EntidadDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
public class EntidadesApiClient {

    private final WebClient webClient;

    public EntidadesApiClient(@Qualifier("donacionesWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public List<EntidadDTO> obtenerEntidades() {
        return webClient.get()
                .uri("/entidades-beneficiarias")
                .retrieve()
                .bodyToFlux(EntidadDTO.class)
                .collectList()
                .block();
    }

    public EntidadDTO obtenerEntidad(Long idEntidad) {
        return webClient.get()
                .uri("/entidades-beneficiarias/{id}", idEntidad)
                .retrieve()
                .bodyToMono(EntidadDTO.class)
                .block();
    }
}
