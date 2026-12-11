package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.AdminEncabezadoService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.LogisticaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.core.codec.CodecException;
import java.util.List;
import java.util.function.Supplier;

@Slf4j
@Controller
@RequestMapping("/admin/logistica")
@RequiredArgsConstructor
public class LogisticaWebController {

    private final LogisticaService logisticaService;
    private final AdminEncabezadoService adminEncabezadoService;
    private final ar.edu.utn.frba.ddsi.donatrack_frontend.services.LogisticaAdministracionService administracion;

    @GetMapping
    public String verLogistica(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size, Model model, jakarta.servlet.http.HttpSession session,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String ejecucionId,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String rutaId) {
        List<CamionDTO> camiones = cargar(model, "camiones", logisticaService::obtenerCamionesParaPanel,
                "errorCamiones", "No se pudo consultar la flota. Intentá nuevamente más tarde.");
        if (camiones != null) {
            model.addAttribute("totalCamiones", camiones.size());
            model.addAttribute("camionesDisponibles", camiones.stream().filter(c -> Boolean.TRUE.equals(c.getDisponibleParaPlanificacion())).count());
            model.addAttribute("camionesEnRecorrido", camiones.stream().filter(c -> "EN_RECORRIDO".equals(c.getEstado())).count());
        }
        cargar(model, "entregasActivas", logisticaService::obtenerEntregasEnTraslado,
                "errorEntregas", "No se pudo consultar la cantidad de entregas en traslado.");
        cargar(model, "estadisticas", adminEncabezadoService::obtenerEstadisticas,
                "errorEstadisticas", "Las estadísticas generales no están disponibles.");
        cargar(model, "actividadMensual", adminEncabezadoService::obtenerActividadMensual,
                "errorActividad", "No se pudo consultar la actividad mensual.");
        cargar(model, "camionesActivos", adminEncabezadoService::obtenerCamionesActivos,
          "errorCamionesActivos", "No se pudieron consultar los camiones activos.");
        int pagina = Math.max(0, page);
        int tamanio = Math.max(1, Math.min(100, size));
        var paginaEntregas = cargar(model, "paginaEntregas", () -> logisticaService.obtenerEntregasParaPanel(pagina, tamanio),
                "errorListadoEntregas", "No se pudieron consultar las entregas.");
        model.addAttribute("entregas", paginaEntregas == null || paginaEntregas.getContent() == null
                ? List.of() : paginaEntregas.getContent());
        model.addAttribute("tamanioPagina", tamanio);
        cargar(model, "donacionesPendientes", administracion::pendientes, "errorDonaciones", "No se pudieron consultar las donaciones pendientes.");
        try {
            cargar(model, "rutas", administracion::rutas, "errorRutas", "No se pudieron consultar las rutas.");
            if (rutaId != null && !rutaId.isBlank()) cargar(model, "rutaDetalle", () -> administracion.ruta(rutaId), "errorRutaDetalle", "No se pudo obtener la ruta solicitada.");
        } catch (WebClientResponseException.Forbidden ex) {
            model.addAttribute("errorRutas", "Tu usuario no tiene el permiso necesario para consultar rutas.");
        }
        var envio = administracion.envio(session);
        String consultarId = ejecucionId != null && !ejecucionId.isBlank() ? ejecucionId : envio.getEjecucionId();
        if (consultarId != null) {
            model.addAttribute("ejecucionId", consultarId);
            cargar(model, "detallePlanificacion", () -> administracion.consultar(consultarId, session), "errorPlanificacion", "No se pudo consultar la ejecución. Podés reintentar la consulta sin volver a enviarla.");
        }
        model.addAttribute("envioPlanificacion", envio);
        if (!model.containsAttribute("camionFormulario")) model.addAttribute("camionFormulario", new ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionFormulario(null, null, null, null, null));
        return "admin/logistica";
    }

    private <T> T cargar(Model model, String atributo, Supplier<T> consulta, String error, String mensaje) {
        try {
            T resultado = consulta.get();
            if (resultado == null) throw new IllegalStateException("Respuesta sin contenido");
            model.addAttribute(atributo, resultado);
            return resultado;
        } catch (WebClientResponseException.Unauthorized | WebClientResponseException.Forbidden ex) {
            // Conservar los manejadores de sesión vencida y permisos del frontend.
            throw ex;
        } catch (WebClientException | IllegalStateException | CodecException ex) {
            model.addAttribute(error, mensaje);
            return null;
        }
    }

    @PostMapping("/camiones")
    public String registrarCamion(@ModelAttribute CamionCreateDTO camionDTO) {
        try {
            logisticaService.crearCamion(camionDTO);
        } catch (Exception e) {
            log.error("Error al registrar camión: {}", e.getMessage());
        }
        return "redirect:/admin/logistica";
    }
    @PostMapping("/camiones/eliminar/{patente}")
    public String eliminarCamion(@PathVariable String patente) {
        try {
            logisticaService.eliminarCamion(patente);
        } catch (Exception e) {
            log.error("Error al eliminar camión {}: {}", patente, e.getMessage());
        }
        return "redirect:/admin/logistica";
    }
    @PostMapping("/entregas/{id}/volver-pendiente")
    public String volverEntregaAPendiente(@PathVariable String id,
                                          @RequestParam(required = false) String observacion,
                                          Authentication auth) {
        try {
            String usuario = auth != null ? auth.getName() : "admin";
            String obs = (observacion == null || observacion.isBlank())
                    ? "Devuelta a pendiente desde el panel de logística"
                    : observacion.trim();
            logisticaService.volverAPendiente(id, obs, usuario);
        } catch (Exception e) {
            log.error("Error al volver a pendiente la entrega {}: {}", id, e.getMessage());
        }
        return "redirect:/admin/logistica";
    }
}