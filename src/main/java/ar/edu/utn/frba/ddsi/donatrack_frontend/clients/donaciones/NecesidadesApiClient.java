package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.NecesidadDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
public class NecesidadesApiClient {

    private final WebClient webClient;

    public NecesidadesApiClient(@Qualifier("donacionesWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public List<NecesidadDTO> obtenerDeEntidad(Long idEntidad) {
        return webClient.get()
                .uri("/entidades-beneficiarias/{id}/necesidades", idEntidad)
                .retrieve()
                .bodyToFlux(NecesidadDTO.class)
                .collectList()
                .block();
    }

    public NecesidadDTO crear(Long idEntidad, NecesidadCreateDTO necesidad) {
        return webClient.post()
                .uri("/entidades-beneficiarias/{id}/necesidades", idEntidad)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(necesidad)
                .retrieve()
                .bodyToMono(NecesidadDTO.class)
                .block();
    }
}