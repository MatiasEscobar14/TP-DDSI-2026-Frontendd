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
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AsignacionesService {

    private static final DonacionFiltroDTO EN_DEPOSITO = new DonacionFiltroDTO(EstadoDonacion.EN_DEPOSITO, null, null, null, null, null);

    private final DonacionesService donacionesService;
    private final MatchmakingApiClient matchmakingApiClient;

    public List<DonacionPendienteAsignacionDTO> obtenerPendientes() {
        return donacionesService.buscarConDonante(EN_DEPOSITO).stream()
                .map(this::aPendiente)
                .toList();
    }

    public void procesarADemanda(Long idDonacion) {
        matchmakingApiClient.procesarADemanda(idDonacion);
    }

    public void confirmar(Long idDonacion, Long necesidadId) {
        matchmakingApiClient.confirmar(idDonacion, necesidadId);
    }

    private DonacionPendienteAsignacionDTO aPendiente(DetalleDonacionDTO donacion) {
        ResultadoMatchmakingDTO resultado = obtenerResultadoOVacio(donacion.id());
        boolean procesada = resultado != null;
        List<CandidataAsignacionDTO> candidatas = procesada
                ? resultado.necesidades().stream().map(this::aCandidata).toList()
                : List.of();

        return new DonacionPendienteAsignacionDTO(donacion.id(), donacion.titulo(), donacion.descripcion(),
                donacion.donante(), procesada, candidatas);
    }

    private ResultadoMatchmakingDTO obtenerResultadoOVacio(Long idDonacion) {
        try {
            return matchmakingApiClient.obtenerResultados(idDonacion);
        } catch (WebClientResponseException.NotFound ex) {
            return null;
        }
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