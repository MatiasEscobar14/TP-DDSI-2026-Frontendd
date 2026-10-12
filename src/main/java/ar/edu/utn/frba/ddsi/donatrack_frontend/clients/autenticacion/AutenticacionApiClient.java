package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.autenticacion;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.AuthResponseDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.LoginRequestDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RegistroUsuarioDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component
public class AutenticacionApiClient {

    private final WebClient webClient;

    public AutenticacionApiClient(@Qualifier("autenticacionWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        return webClient.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AuthResponseDTO.class)
                .block();
    }

    public AuthResponseDTO registrar(RegistroUsuarioDTO request) {
        return webClient.post()
                .uri("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AuthResponseDTO.class)
                .block();
    }

    public Map<String, Object> refresh(String refreshToken) {
        return webClient.post()
                .uri("/api/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("refreshToken", refreshToken))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
}
