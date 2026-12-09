package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.ResultadoMatchmakingDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
public class MatchmakingApiClient {
    private final WebClient webClient;

    public MatchmakingApiClient(@Qualifier("donacionesWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    // Una sola llamada para todas las donaciones: el back limita las requests a matchmaking por IP.
    // Las donaciones que todavía no se procesaron no vienen en la respuesta.
    public List<ResultadoMatchmakingDTO> obtenerResultados(List<Long> idsDonacion) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/matchmaking/resultados")
                        .queryParam("donaciones", idsDonacion.toArray())
                        .build())
                .retrieve()
                .bodyToFlux(ResultadoMatchmakingDTO.class)
                .collectList()
                .block();
    }

    public ResultadoMatchmakingDTO procesarADemanda(Long idDonacion) {
        return webClient.post()
                .uri("/matchmaking/donaciones/{id}/procesar", idDonacion)
                .retrieve()
                .bodyToMono(ResultadoMatchmakingDTO.class)
                .block();
    }

    public DonacionDTO confirmar(Long idDonacion, Long necesidadId) {
        return webClient.post()
                .uri("/matchmaking/donaciones/{id}/confirmar", idDonacion)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new ConfirmarAsignacionRequest(necesidadId))
                .retrieve()
                .bodyToMono(DonacionDTO.class)
                .block();
    }

    private record ConfirmarAsignacionRequest(Long necesidadId) {}
}