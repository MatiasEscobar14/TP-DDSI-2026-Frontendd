package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.ResultadoMatchmakingDTO;
import org.springframework.beans.factory.annotation.Qualifier;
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
}