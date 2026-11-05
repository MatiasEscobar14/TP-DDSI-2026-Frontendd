package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.ResultadoMatchmakingDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class MatchmakingApiClient {
    private final WebClient webClient;

    public MatchmakingApiClient(@Qualifier("donacionesWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public ResultadoMatchmakingDTO obtenerResultados(Long idDonacion) {
        return webClient.get()
                .uri("/matchmaking/donaciones/{id}/resultados", idDonacion)
                .retrieve()
                .bodyToMono(ResultadoMatchmakingDTO.class)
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