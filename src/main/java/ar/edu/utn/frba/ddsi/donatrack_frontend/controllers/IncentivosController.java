package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos.EstadoMision;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.IncentivosService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/incentivos")
@RequiredArgsConstructor
public class IncentivosController {

    private final IncentivosService incentivosService;

    @GetMapping("/misiones/activas")
    public String misionesActivas(Model model) {
        return cargar(model, EstadoMision.EN_CURSO, "donante/misiones-activas");
    }

    @GetMapping("/misiones/completadas")
    public String misionesCompletadas(Model model) {
        return cargar(model, EstadoMision.COMPLETADA, "donante/misiones-completadas");
    }

    @GetMapping("/misiones/disponibles")
    public String misionesDisponibles(Model model) {
        return cargar(model, EstadoMision.DISPONIBLE, "donante/misiones-disponibles");
    }

    private String cargar(Model model, EstadoMision estado, String vista) {
        long donanteId = 1; //Para la demo
        model.addAttribute("misiones", incentivosService.obtenerMisiones(donanteId, estado));
        model.addAttribute("insignias", incentivosService.obtenerInsignias(donanteId));
        return vista;
    }
}
