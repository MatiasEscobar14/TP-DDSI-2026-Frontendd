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
    public DonanteIncentivosResponse obtenerDonante(UsuarioAutenticado u) { return api.obtenerDonante(u); }
    public MetricasResponse obtenerMetricas(UsuarioAutenticado u) { return api.obtenerMetricas(u); }
    public List<MisionResponse> obtenerMisiones(UsuarioAutenticado u) { return api.obtenerMisiones(u); }
    public List<InsigniaResponse> obtenerInsignias(UsuarioAutenticado u) { return api.obtenerInsignias(u); }
    public RankingDTO obtenerActual() { return api.obtenerActual(); }
    public RankingDTO obtenerRanking(int anio, int mes) { return api.obtenerRanking(anio, mes); }
    public HistorialRankingsResponse obtenerHistorial(int pagina) { return api.obtenerHistorial(pagina); }
    public RankingDTO generarRanking(int anio, int mes) { return api.generarRanking(anio, mes); }
}
