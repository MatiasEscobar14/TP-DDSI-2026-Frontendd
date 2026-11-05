package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.autenticacion;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.AuthResponseDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.CambioContraseniaRequestDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.LoginRequestDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RegistroUsuarioDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.TokenResponseDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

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

    public void eliminarUsuario(Long usuarioId, String accessToken) {
        webClient.delete()
                .uri("/api/auth/usuarios/{id}", usuarioId)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    public void cambiarContrasenia(CambioContraseniaRequestDTO request, String accessToken) {
        webClient.put()
                .uri("/api/auth/contrasenia")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    // Devuelve un Mono porque lo usa AccessTokenFilter en medio de otra llamada, donde no se puede bloquear
    public Mono<TokenResponseDTO> refrescar(String refreshToken) {
        return webClient.post()
                .uri("/api/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("refreshToken", refreshToken))
                .retrieve()
                .bodyToMono(TokenResponseDTO.class);
    }
}
