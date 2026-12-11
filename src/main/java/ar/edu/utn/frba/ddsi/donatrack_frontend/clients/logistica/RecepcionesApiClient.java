package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.RecepcionDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

// Endpoints públicos de logística: funcionan con o sin usuario logueado
@Component
public class RecepcionesApiClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final WebClient webClient;

    public RecepcionesApiClient(@Qualifier("logisticaWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public List<RecepcionDTO> obtener(List<Long> idsDonacion) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/recepciones").queryParam("idsDonacion", idsDonacion).build())
                .retrieve()
                .bodyToFlux(RecepcionDTO.class)
                .collectList()
                .block(TIMEOUT);
    }

    public ResponseEntity<byte[]> obtenerFoto(Long idDonacion, int indice) {
        return webClient.get()
                .uri("/recepciones/{idDonacion}/fotos/{indice}", idDonacion, indice)
                .retrieve()
                .toEntity(byte[].class)
                .block(TIMEOUT);
    }
}
