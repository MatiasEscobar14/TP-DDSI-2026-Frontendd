package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;
import java.util.List;
public record EjecucionPlanificacionDTO(Ejecucion ejecucion, String estadoProcesamiento, Boolean finalizada,
        Boolean alcanceDonacionesExplicito, List<Solicitud> solicitudes, List<Long> donacionesSinSolicitud) {
    public record Ejecucion(String id, String estado, String creada, String error, List<Long> donacionIds, List<String> camionIds) {}
    public record Solicitud(String requestId, String ejecucionId, String estado, Boolean finalizada, String error,
            List<String> rutaIds, List<DonacionResultado> donacionesAsignadas, List<DonacionResultado> donacionesPendientes) {}
    public record DonacionResultado(String idEntrega, Long idDonacion) {}
}
