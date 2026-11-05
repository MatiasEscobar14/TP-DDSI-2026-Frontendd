package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.incentivos;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos.InsigniaResponse;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos.MisionResponse;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

@Component
public class IncentivosApiClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final WebClient webClient;

    public IncentivosApiClient(@Qualifier("incentivosWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public List<MisionResponse> obtenerMisiones(UsuarioAutenticado usuario) {
        return webClient.get()
                .uri("/donante/{id}/misiones", usuario.getDonanteId())
                .headers(headers -> headers.setBearerAuth(usuario.getAccessToken()))
                .retrieve()
                .bodyToFlux(MisionResponse.class)
                .collectList()
                .block(TIMEOUT);
    }

    public List<InsigniaResponse> obtenerInsignias(UsuarioAutenticado usuario) {
        return webClient.get()
                .uri("/donante/{id}/insignias", usuario.getDonanteId())
                .headers(headers -> headers.setBearerAuth(usuario.getAccessToken()))
                .retrieve()
                .bodyToFlux(InsigniaResponse.class)
                .collectList()
                .block(TIMEOUT);
    }
}
