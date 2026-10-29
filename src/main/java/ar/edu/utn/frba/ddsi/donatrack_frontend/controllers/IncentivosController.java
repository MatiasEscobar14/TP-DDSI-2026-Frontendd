package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos.EstadoMision;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.IncentivosService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("")
@RequiredArgsConstructor
public class IncentivosController {

    private final IncentivosService incentivosService;

    @GetMapping("/donante/misiones-activas")
    @PreAuthorize("hasAnyRole('DONANTE_HUMANO')")
    public String misionesActivas(@AuthenticationPrincipal UsuarioAutenticado usuario,
                                  Model model) {
        if (usuario.getDonanteId() == null) {
            model.addAttribute("perfilFaltante", true);
            return "donante/misiones-activas";
        }

        return cargar(model,
                EstadoMision.EN_CURSO,
                usuario,
                "donante/misiones-activas");
    }

    @GetMapping("/donante/misiones-completadas")
    @PreAuthorize("hasAnyRole('DONANTE_HUMANO')")
    public String misionesCompletadas(@AuthenticationPrincipal UsuarioAutenticado usuario,
                                      Model model) {
        if (usuario.getDonanteId() == null) {
            model.addAttribute("perfilFaltante", true);
            return "donante/misiones-activas";
        }

        return cargar(model,
                EstadoMision.COMPLETADA,
                usuario,
                "donante/misiones-completadas");
    }

    @GetMapping("/donante/misiones-disponibles")
    @PreAuthorize("hasAnyRole('DONANTE_HUMANO')")
    public String misionesDisponibles(@AuthenticationPrincipal UsuarioAutenticado usuario,
                                      Model model) {
        if (usuario.getDonanteId() == null) {
            model.addAttribute("perfilFaltante", true);
            return "donante/misiones-activas";
        }

        return cargar(model,
                EstadoMision.DISPONIBLE,
                usuario,
                "donante/misiones-disponibles");
    }

    private String cargar(Model model, EstadoMision estado, UsuarioAutenticado usuario, String vista) {
        model.addAttribute("misiones", incentivosService.obtenerMisiones(usuario, estado));
        model.addAttribute("insignias", incentivosService.obtenerInsignias(usuario));
        return vista;
    }
}
