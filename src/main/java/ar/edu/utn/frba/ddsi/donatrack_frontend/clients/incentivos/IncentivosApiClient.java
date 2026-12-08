package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.incentivos;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.List;
@Component
public class IncentivosApiClient {
    private static final Duration TIMEOUT = Duration.ofSeconds(10);
    private final WebClient webClient;
    public IncentivosApiClient(@Qualifier("incentivosWebClient") WebClient webClient) { this.webClient = webClient; }
    private <T> T obtener(String uri, Class<T> tipo, Object... parametros) {
        return webClient.get().uri(uri, parametros).retrieve().bodyToMono(tipo)
            .switchIfEmpty(reactor.core.publisher.Mono.error(new IllegalStateException("Respuesta vacía de Incentivos"))).block(TIMEOUT);
    }
    private Long identidad(UsuarioAutenticado usuario) {
        if (usuario == null || usuario.getDonanteId() == null) throw new IllegalArgumentException("Falta el perfil de donante");
        return usuario.getDonanteId();
    }
    public DonanteIncentivosResponse obtenerDonante(UsuarioAutenticado usuario) {
        return obtener("/donante/{id}", DonanteIncentivosResponse.class, identidad(usuario));
    }
    public MetricasResponse obtenerMetricas(UsuarioAutenticado usuario) {
        return obtener("/donante/{id}/metricas", MetricasResponse.class, identidad(usuario));
    }
    public List<MisionResponse> obtenerMisiones(UsuarioAutenticado usuario) {
        return List.of(obtener("/donante/{id}/misiones", MisionResponse[].class, identidad(usuario)));
    }
    public List<InsigniaResponse> obtenerInsignias(UsuarioAutenticado usuario) {
        return List.of(obtener("/donante/{id}/insignias", InsigniaResponse[].class, identidad(usuario)));
    }
    public RankingDTO obtenerActual() { return obtener("/rankings/actual", RankingDTO.class); }
    public RankingDTO obtenerRanking(int anio, int mes) { return obtener("/rankings/{anio}/{mes}", RankingDTO.class, anio, mes); }
    public HistorialRankingsResponse obtenerHistorial(int pagina) {
        return obtener("/rankings?pagina={pagina}&cantidad=12", HistorialRankingsResponse.class, pagina);
    }
    public RankingDTO generarRanking(int anio, int mes) {
        return webClient.post().uri("/rankings?anio={anio}&mes={mes}", anio, mes).retrieve().bodyToMono(RankingDTO.class)
            .switchIfEmpty(reactor.core.publisher.Mono.error(new IllegalStateException("Generación sin respuesta"))).block(TIMEOUT);
    }
}
