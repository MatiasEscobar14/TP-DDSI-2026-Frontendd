package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.services.LogisticaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/logistica")
@RequiredArgsConstructor
public class LogisticaWebController {

    private final LogisticaService logisticaService;

    @GetMapping
    public String verLogistica(Model model) {
        model.addAttribute("camiones", logisticaService.obtenerCamiones());
        model.addAttribute("entregas", logisticaService.obtenerEntregas());
        return "admin/logistica"; 
    }
}