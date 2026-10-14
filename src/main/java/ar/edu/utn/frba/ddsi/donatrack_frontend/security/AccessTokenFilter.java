package ar.edu.utn.frba.ddsi.donatrack_frontend.security;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.autenticacion.AutenticacionApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

/**
 * Agrega el access token del usuario logueado a las llamadas a los servicios de backend.
 * Si el servicio responde 401 (token vencido), pide uno nuevo con el refresh token, lo guarda
 * en la sesión y reintenta una vez. Si el refresh también falla, el 401 llega al
 * GlobalExceptionHandler, que manda a iniciar sesión de nuevo.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AccessTokenFilter implements ExchangeFilterFunction {

    private final AutenticacionApiClient autenticacionApiClient;

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        UsuarioAutenticado usuario = usuarioLogueado();
        // Si la llamada ya trae su token (registro y login, antes de armar la sesion) se respeta
        if (request.headers().containsHeader(HttpHeaders.AUTHORIZATION)
                || usuario == null || usuario.getAccessToken() == null || usuario.getAccessToken().isBlank()) {
            return next.exchange(request);
        }

        return next.exchange(conToken(request, usuario.getAccessToken()))
                .flatMap(response -> {
                    if (response.statusCode() != HttpStatus.UNAUTHORIZED || usuario.getRefreshToken() == null) {
                        return Mono.just(response);
                    }
                    log.info("Access token vencido para {}, se pide uno nuevo", usuario.getUsername());
                    return response.releaseBody()
                            .then(autenticacionApiClient.refrescar(usuario.getRefreshToken()))
                            .flatMap(tokens -> {
                                usuario.setAccessToken(tokens.getAccessToken());
                                return next.exchange(conToken(request, tokens.getAccessToken()));
                            });
                });
    }

    private UsuarioAutenticado usuarioLogueado() {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof UsuarioAuthenticationToken auth) {
            return auth.getPrincipal();
        }
        return null;
    }

    private ClientRequest conToken(ClientRequest request, String token) {
        return ClientRequest.from(request)
                .headers(headers -> headers.setBearerAuth(token))
                .build();
    }
}
