package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.error.ErrorResponseDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.AsignacionesService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.AdminEncabezadoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequestMapping("/admin/asignaciones")
@RequiredArgsConstructor
public class AsignacionesController {

    private final AsignacionesService asignacionesService;
    private final AdminEncabezadoService adminEncabezadoService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String verAsignaciones(Model model) {
        model.addAttribute("estadisticas", adminEncabezadoService.obtenerEstadisticas());
        model.addAttribute("actividadMensual", adminEncabezadoService.obtenerActividadMensual());
        model.addAttribute("camionesActivos", adminEncabezadoService.obtenerCamionesActivos());
        model.addAttribute("donaciones", asignacionesService.obtenerPendientes());
        return "admin/asignaciones";
    }

    @PostMapping("/{id}/procesar")
    @PreAuthorize("hasRole('ADMIN')")
    public String procesarADemanda(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            asignacionesService.procesarADemanda(id);
        } catch (WebClientResponseException.BadRequest | WebClientResponseException.NotFound ex) {
            redirectAttributes.addFlashAttribute("errorGestion", mensajeDelBackend(ex));
        }
        return "redirect:/admin/asignaciones";
    }

    @PostMapping("/{id}/confirmar")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('ASIGNAR_ENTIDAD_A_DONACION')")
    public String confirmarAsignacion(@PathVariable Long id, @RequestParam Long necesidadId,
                                      RedirectAttributes redirectAttributes) {
        try {
            asignacionesService.confirmar(id, necesidadId);
            redirectAttributes.addFlashAttribute("exito", "Se asignó la donación #" + id + " correctamente.");
        } catch (WebClientResponseException.BadRequest | WebClientResponseException.NotFound ex) {
            redirectAttributes.addFlashAttribute("errorGestion", mensajeDelBackend(ex));
        }
        return "redirect:/admin/asignaciones";
    }

    // Mismo criterio que AdminDonacionesController: si el cuerpo no tiene el formato esperado se usa un mensaje genérico
    private String mensajeDelBackend(WebClientResponseException ex) {
        try {
            ErrorResponseDTO error = ex.getResponseBodyAs(ErrorResponseDTO.class);
            if (error != null && error.message() != null && !error.message().isBlank()) {
                return error.message();
            }
        } catch (RuntimeException e) {
            log.debug("No se pudo leer el cuerpo de error del backend", e);
        }
        return "La solicitud tiene datos inválidos.";
    }
}
