package ar.edu.utn.frba.ddsi.donatrack_frontend.services;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LogisticaAdministracionService {
    private final CamionesApiClient camiones;
    private final DonacionesLogisticaApiClient donaciones;
    private final RutasApiClient rutas;
    private final PlanificacionApiClient planificacion;
    public void consultarResultadoOptimizador(String requestId) { planificacion.consultarResultadoOptimizador(requestId); }
    public List<DonacionPendienteDTO> pendientes() { return donaciones.pendientes(); }
    public List<RutaDTO> rutas() { return rutas.listar(); }
    public RutaDTO ruta(String id) { return rutas.obtener(id); }
    public void guardarCamion(String id, CamionFormulario dto) {
        if (id == null || id.isBlank()) camiones.crear(dto); else camiones.modificar(id, dto);
    }
    public void eliminar(String id) { camiones.eliminar(id); }
    public void conductor(String id, String usuario) { camiones.conductor(id, usuario); }
    public void regreso(String id) { camiones.regreso(id); }
    public void medir(Long id, DonacionesLogisticaApiClient.Medidas dto) { donaciones.medir(id, dto); }

    @Getter
    public static class Envio implements java.io.Serializable {
        private String token = UUID.randomUUID().toString();
        private String tokenEnviado;
        private String ejecucionId;
        private boolean bloqueado;
        private boolean incierto;
    }
    public Envio envio(HttpSession session) {
        synchronized (session) {
            Envio envio = (Envio) session.getAttribute("logistica.envio");
            if (envio == null) { envio = new Envio(); session.setAttribute("logistica.envio", envio); }
            return envio;
        }
    }
    // Evita doble clic, reenvío del POST y envíos simultáneos desde pestañas de la misma sesión.
    public String ejecutar(HttpSession session, String token, String modo, List<Long> donacionIds, List<String> camionIds) {
        synchronized (session) {
            Envio envio = envio(session);
            if (token != null && token.equals(envio.tokenEnviado) && envio.ejecucionId != null) return envio.ejecucionId;
            if (envio.bloqueado) throw new IllegalStateException("Ya hay una solicitud en curso o con resultado de envío incierto. Consultá su estado antes de volver a ejecutar.");
            if (!envio.token.equals(token)) throw new IllegalArgumentException("El formulario ya fue enviado. Actualizá el panel.");
            PlanificacionApiClient.Alcance alcance;
            if ("GENERAL".equals(modo)) alcance = null;
            else if ("SELECCION".equals(modo) && donacionIds != null && !donacionIds.isEmpty() && camionIds != null && !camionIds.isEmpty())
                alcance = new PlanificacionApiClient.Alcance(donacionIds, camionIds);
            else throw new IllegalArgumentException("Para planificar con selección elegí al menos una donación y un camión, o elegí explícitamente planificación general.");
            envio.bloqueado = true; envio.tokenEnviado = token; envio.ejecucionId = null;
            try {
                var respuesta = planificacion.ejecutar(alcance);
                if (respuesta == null || respuesta.id() == null || respuesta.id().isBlank()) throw new IllegalStateException("Respuesta de ejecución incompleta");
                envio.ejecucionId = respuesta.id(); return respuesta.id();
            } catch (WebClientResponseException ex) {
                if (ex.getStatusCode().is4xxClientError()) { envio.bloqueado = false; envio.token = UUID.randomUUID().toString(); }
                else envio.incierto = true;
                throw ex;
            } catch (RuntimeException ex) { envio.incierto = true; throw ex; }
        }
    }
    public void vincularRecuperada(String id, HttpSession session) {
        var detalle = planificacion.consultar(id);
        if (detalle == null || detalle.ejecucion() == null || !id.equals(detalle.ejecucion().id()) || detalle.finalizada() == null)
            throw new IllegalStateException("No se pudo verificar la ejecución recuperada.");
        synchronized (session) {
            var envio = envio(session);
            if (!envio.incierto) throw new IllegalArgumentException("No hay un envío incierto para recuperar.");
            envio.ejecucionId = id; envio.incierto = false;
            envio.bloqueado = !Boolean.TRUE.equals(detalle.finalizada());
            if (!envio.bloqueado) envio.token = UUID.randomUUID().toString();
        }
    }

    public EjecucionPlanificacionDTO consultar(String id, HttpSession session) {
        var detalle = planificacion.consultar(id);
        if (detalle == null || detalle.finalizada() == null) throw new IllegalStateException("Respuesta de planificación incompleta");
        synchronized (session) {
            var envio = envio(session);
            if (id.equals(envio.ejecucionId) && Boolean.TRUE.equals(detalle.finalizada()) && envio.bloqueado) {
                envio.bloqueado = false; envio.incierto = false; envio.token = UUID.randomUUID().toString();
            }
        }
        return detalle;
    }
}
