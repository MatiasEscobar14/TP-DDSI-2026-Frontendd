package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EjecucionPlanificacionDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.List;

@Service
public class PlanificacionApiClient {
    private final WebClient web;
    public PlanificacionApiClient(@Qualifier("logisticaWebClient") WebClient web) { this.web = web; }
    public record Alcance(List<Long> donacionIds, List<String> camionIds) {}
    public EjecucionPlanificacionDTO.Ejecucion ejecutar(Alcance alcance) {
        var request = web.post().uri("/planificaciones/ejecutar");
        return (alcance == null ? request : request.bodyValue(alcance)).retrieve()
                .bodyToMono(EjecucionPlanificacionDTO.Ejecucion.class).block(Duration.ofSeconds(15));
    }
    public void consultarResultadoOptimizador(String requestId) {
        web.post().uri("/planificaciones/{requestId}/consultar-resultado", requestId).retrieve()
                .toBodilessEntity().block(Duration.ofSeconds(30));
    }
    public EjecucionPlanificacionDTO consultar(String id) {
        return web.get().uri("/planificaciones/ejecuciones/{id}/detalle", id).retrieve()
                .bodyToMono(EjecucionPlanificacionDTO.class).block(Duration.ofSeconds(10));
    }
}
