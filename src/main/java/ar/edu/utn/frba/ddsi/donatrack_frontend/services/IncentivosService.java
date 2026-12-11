package ar.edu.utn.frba.ddsi.donatrack_frontend.services;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.incentivos.IncentivosApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
@RequiredArgsConstructor
public class IncentivosService {
    private final IncentivosApiClient api;
    public DonanteIncentivosResponse obtenerDonante(UsuarioAutenticado u) {
        try { return api.obtenerDonante(u); }
        catch (org.springframework.web.reactive.function.client.WebClientResponseException.NotFound ex) {
            return new DonanteIncentivosResponse(u.getDonanteId(), "Colaborador",
                    new DonanteIncentivosResponse.ProgresoCategoria("Colaborador", null,
                            misionesIniciales().stream().map(m -> new DonanteIncentivosResponse.MisionRequerida(m.misionId(), m.nombre())).toList()));
        }
    }
    public MetricasResponse obtenerMetricas(UsuarioAutenticado u) { return siDonanteAusente(u, () -> api.obtenerMetricas(u), () -> new MetricasResponse(0, 0, 0, java.util.Map.of(), 0, 0, null, 0, 0, null, null)); }
    public List<MisionResponse> obtenerMisiones(UsuarioAutenticado u) { return siDonanteAusente(u, () -> api.obtenerMisiones(u), IncentivosService::misionesIniciales); }
    public List<InsigniaResponse> obtenerInsignias(UsuarioAutenticado u) { return siDonanteAusente(u, () -> api.obtenerInsignias(u), List::of); }
    public RankingDTO obtenerActual() { return api.obtenerActual(); }
    public RankingDTO obtenerRanking(int anio, int mes) { return api.obtenerRanking(anio, mes); }
    public HistorialRankingsResponse obtenerHistorial(int pagina) { return api.obtenerHistorial(pagina); }
    public RankingDTO generarRanking(int anio, int mes) { return api.generarRanking(anio, mes); }
    private <T> T siDonanteAusente(UsuarioAutenticado u, java.util.function.Supplier<T> consulta,
                                   java.util.function.Supplier<T> fallback) {
        try { return consulta.get(); }
        catch (org.springframework.web.reactive.function.client.WebClientResponseException.NotFound ex) {
            // Confirmar que falta el donante, no solamente el recurso consultado.
            try { api.obtenerDonante(u); }
            catch (org.springframework.web.reactive.function.client.WebClientResponseException.NotFound ausente) {
                return fallback.get();
            }
            throw ex;
        }
    }

    private static List<MisionResponse> misionesIniciales() {
        // IDs exclusivamente visuales; nunca se persisten ni se envían al backend.
        return List.of(inicial(1L, "Hábil Donador", 11, true), inicial(2L, "Completitud", 2, false),
                inicial(3L, "Donaciones Exitosas", 1, false), inicial(4L, "Racha", 2, false));
    }

    private static MisionResponse inicial(long id, String nombre, int objetivo, boolean actual) {
        return new MisionResponse(id, nombre + " - Colaborador", actual ? EstadoMision.EN_CURSO : EstadoMision.DISPONIBLE,
                0, null, null, objetivo, objetivo, actual, !actual, "Colaborador", "Colaborador", null);
    }
}
