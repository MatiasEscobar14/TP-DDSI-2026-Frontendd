package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.notificaciones.NotificacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.ui.Model;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class NotificacionController {
    private final NotificacionService notificacionService;

    @GetMapping("/entidad/notificaciones")
    @PreAuthorize("hasAuthority('CONSULTAR_NOTIFICACIONES')")
    public String listar(Model model) {
        List<NotificacionDTO> notificaciones = notificacionService.obtenerTodasLasNotificaciones();
        model.addAttribute("notificaciones", notificaciones);
        return "entidad/notificaciones";
    }

    @GetMapping("/entidad/notificaciones/{id}")
    @PreAuthorize("hasAuthority('CONSULTAR_NOTIFICACIONES')")
    public String verDetalleNotificacion(@PathVariable Long id, Model model) {
        NotificacionDTO notificacion = notificacionService.obtenerNotificacionPorId(id);

        model.addAttribute("notificacion", notificacion);
        model.addAttribute("titulo", "Detalle de la Notificación");

        return "entidad/notificaciones/detalle";
    }

}