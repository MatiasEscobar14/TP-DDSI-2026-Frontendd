package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.DonacionPendienteDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.List;
@Service
public class DonacionesLogisticaApiClient {
    private final WebClient web;
    public DonacionesLogisticaApiClient(@Qualifier("donacionesWebClient") WebClient web) { this.web = web; }
    public record Medidas(Double pesoTotalKg, Double volumenTotalM3) {}
    public List<DonacionPendienteDTO> pendientes() {
        return web.get().uri("/admin/donaciones/pendientes-planificacion").retrieve().bodyToFlux(DonacionPendienteDTO.class)
                .collectList().block(Duration.ofSeconds(10));
    }
    public void medir(Long id, Medidas medidas) {
        web.put().uri("/donaciones/{id}/medidas-logisticas", id).bodyValue(medidas).retrieve().toBodilessEntity().block(Duration.ofSeconds(10));
    }
}
