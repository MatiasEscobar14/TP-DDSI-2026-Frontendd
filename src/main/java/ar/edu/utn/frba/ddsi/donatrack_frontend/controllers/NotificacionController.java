package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.exceptions.NotFoundException;
import ar.edu.utn.frba.ddsi.donatrack_frontend.models.dto.NotificacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {
    private final NotificacionService notificacionService;

    @GetMapping("/listar")
    public String listar(Model model) {
        List<NotificacionDTO> notificaciones = notificacionService.obtenerTodasLasNotificaciones();
        model.addAttribute("notificaciones", notificaciones);
        return "notificaciones/lista";
    }

    @GetMapping("/{id}")
    public String verDetalleNotificacion(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            NotificacionDTO notificacion = notificacionService.obtenerNotificacionPorId(id).get();

            model.addAttribute("notificacion", notificacion);
            model.addAttribute("titulo", "Detalle de la Notificación");

            return "notificaciones/detalle";
        }
        catch (NotFoundException ex) {
            redirectAttributes.addFlashAttribute("mensaje", ex.getMessage());
            return "redirect:/404";
        }
    }

}