package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.models.dto.NotificacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import java.util.List;

@Controller
@RequestMapping("/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {
    private final NotificacionService notificacionService;

    @RequestMapping("/listar")
    public String listar(Model model) {
        List<NotificacionDTO> notificaciones = notificacionService.obtenerTodasLasNotificaciones();
        model.addAttribute("notificaciones", notificaciones);
        return "notificaciones/lista";
    }



}
