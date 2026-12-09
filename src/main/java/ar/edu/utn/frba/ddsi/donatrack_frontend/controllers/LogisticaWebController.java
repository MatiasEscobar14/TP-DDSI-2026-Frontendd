package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.AdminEncabezadoService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.LogisticaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller
@RequestMapping("/admin/logistica")
@RequiredArgsConstructor
public class LogisticaWebController {

    private final LogisticaService logisticaService;
    @Autowired
    private AdminEncabezadoService adminEncabezadoService;
    @GetMapping
    public String verLogistica(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        int paginaSegura = Math.max(0, page);
        int tamanioSeguro = Math.max(1, size);

        var camiones = logisticaService.obtenerCamiones();
        var paginaEntregas = logisticaService.obtenerEntregas(paginaSegura, tamanioSeguro);
        var entregas = paginaEntregas.getContent();

        long totalCamiones = camiones.size();
        long camionesDisponibles = camiones.stream()
                .filter(c -> Boolean.TRUE.equals(c.getEstaEnDeposito()))
                .count();
        long entregasActivas = entregas.stream()
                .filter(e -> "EN_TRASLADO".equals(e.getEstado()))
                .count();

        model.addAttribute("camiones", camiones);
        model.addAttribute("entregas", entregas);
        model.addAttribute("paginaActual", paginaEntregas.getNumber());
        model.addAttribute("tamanoPagina", tamanioSeguro);
        model.addAttribute("totalPaginas", paginaEntregas.getTotalPages());
        model.addAttribute("totalEntregas", paginaEntregas.getTotalElements());
        model.addAttribute("esPrimeraPagina", paginaEntregas.isFirst());
        model.addAttribute("esUltimaPagina", paginaEntregas.isLast());

        model.addAttribute("totalCamiones", totalCamiones);
        model.addAttribute("camionesDisponibles", camionesDisponibles);
        model.addAttribute("entregasActivas", entregasActivas);

        model.addAttribute("estadisticas", adminEncabezadoService.obtenerEstadisticas());
        model.addAttribute("actividadMensual", adminEncabezadoService.obtenerActividadMensual());
        model.addAttribute("camionesActivos", adminEncabezadoService.obtenerCamionesActivos());

        return "admin/logistica";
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