package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.MatchmakingApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.ResultadoMatchmakingDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.CandidataAsignacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.DetalleDonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.DonacionPendienteAsignacionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AsignacionesService {

    private static final DonacionFiltroDTO EN_DEPOSITO = new DonacionFiltroDTO(EstadoDonacion.EN_DEPOSITO, null, null, null, null, null);

    private final DonacionesService donacionesService;
    private final MatchmakingApiClient matchmakingApiClient;

    public List<DonacionPendienteAsignacionDTO> obtenerPendientes() {
        List<DetalleDonacionDTO> donaciones = donacionesService.buscarConDonante(EN_DEPOSITO);
        Map<Long, ResultadoMatchmakingDTO> resultados = resultadosPorDonacion(donaciones);
        return donaciones.stream()
                .map(donacion -> aPendiente(donacion, resultados.get(donacion.id())))
                .toList();
    }

    public void procesarADemanda(Long idDonacion) {
        matchmakingApiClient.procesarADemanda(idDonacion);
    }

    public void confirmar(Long idDonacion, Long necesidadId) {
        matchmakingApiClient.confirmar(idDonacion, necesidadId);
    }

    // Pide los resultados de todas las donaciones en una sola request: el back limita por IP las
    // llamadas a matchmaking y pedirlos de a uno disparaba 429 con pocas donaciones pendientes.
    private Map<Long, ResultadoMatchmakingDTO> resultadosPorDonacion(List<DetalleDonacionDTO> donaciones) {
        if (donaciones.isEmpty()) {
            return Map.of();
        }
        List<Long> ids = donaciones.stream().map(DetalleDonacionDTO::id).toList();
        return matchmakingApiClient.obtenerResultados(ids).stream()
                .collect(Collectors.toMap(ResultadoMatchmakingDTO::idDonacion, Function.identity(), (a, b) -> b));
    }

    private DonacionPendienteAsignacionDTO aPendiente(DetalleDonacionDTO donacion, ResultadoMatchmakingDTO resultado) {
        boolean procesada = resultado != null;
        List<CandidataAsignacionDTO> candidatas = procesada
                ? resultado.necesidades().stream().map(this::aCandidata).toList()
                : List.of();

        return new DonacionPendienteAsignacionDTO(donacion.id(), donacion.titulo(), donacion.descripcion(),
                donacion.donante(), procesada, candidatas);
    }

    private CandidataAsignacionDTO aCandidata(NecesidadDTO necesidad) {
        boolean recurrente = necesidad.tipoNecesidad() == TipoNecesidad.RECURRENTE;
        return new CandidataAsignacionDTO(
                necesidad.id(),
                necesidad.entidadBeneficiaria(),
                necesidad.descripcion(),
                recurrente ? "Recurrente" : "Extraordinaria",
                cantidad(necesidad.cantidadRequerida()));
    }

    private String cantidad(Integer cantidad) {
        if (cantidad == null) {
            return null;
        }
        return cantidad + (cantidad == 1 ? " unidad" : " unidades");
    }
}