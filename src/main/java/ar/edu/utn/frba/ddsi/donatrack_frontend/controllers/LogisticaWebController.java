package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionCreateDTO;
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
                               @RequestParam(defaultValue = "10") int size,
                               Model model) {
        var camiones = logisticaService.obtenerCamiones();
        var paginaEntregas = logisticaService.obtenerEntregas(page, size);
        var entregas = paginaEntregas.getContent() != null
                ? paginaEntregas.getContent()
                : List.<ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO>of();

        long totalCamiones = camiones.size();

        long camionesDisponibles = camiones.stream()
                .filter(c -> Boolean.TRUE.equals(c.getEstaEnDeposito()))
                .count();
        long camionesActivos = camiones.stream()
                .filter(c -> Boolean.FALSE.equals(c.getEstaEnDeposito()))
                .count();

        long entregasActivas = entregas.stream()
                .filter(e -> "EN_TRASLADO".equals(e.getEstado()))
                .count();

        model.addAttribute("camiones", camiones);
        model.addAttribute("entregas", entregas);
        model.addAttribute("totalCamiones", totalCamiones);
        model.addAttribute("camionesDisponibles", camionesDisponibles);
        model.addAttribute("entregasActivas", entregasActivas);

        model.addAttribute("estadisticas", adminEncabezadoService.obtenerEstadisticas());
        model.addAttribute("actividadMensual", adminEncabezadoService.obtenerActividadMensual());
        model.addAttribute("camionesActivos", adminEncabezadoService.obtenerCamionesActivos());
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