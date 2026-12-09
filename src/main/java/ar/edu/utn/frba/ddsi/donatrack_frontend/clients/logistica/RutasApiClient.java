package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.RutaDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.List;
@Service
public class RutasApiClient {
    private final WebClient web;
    public RutasApiClient(@Qualifier("logisticaWebClient") WebClient web) { this.web = web; }
    public List<RutaDTO> listar() { return web.get().uri("/rutas").retrieve().bodyToFlux(RutaDTO.class).collectList().block(Duration.ofSeconds(10)); }
    public RutaDTO obtener(String id) { return web.get().uri("/rutas/{id}", id).retrieve().bodyToMono(RutaDTO.class).block(Duration.ofSeconds(10)); }
    public RutaDTO iniciar(String id, String usuarioResponsable) {
        return web.post().uri("/rutas/{id}/iniciar", id).bodyValue(java.util.Map.of("usuarioResponsable", usuarioResponsable))
                .retrieve().bodyToMono(RutaDTO.class).block(Duration.ofSeconds(15));
    }
}
