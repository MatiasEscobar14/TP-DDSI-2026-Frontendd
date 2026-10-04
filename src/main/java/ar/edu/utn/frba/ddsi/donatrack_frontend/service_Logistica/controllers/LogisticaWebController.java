package ar.edu.utn.frba.ddsi.donatrack_frontend.service_Logistica.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.service_Logistica.servicies.LogisticaApiService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/logistica")
@RequiredArgsConstructor
public class LogisticaWebController {
    private final LogisticaApiService logisticaApiService;

    @GetMapping
    public String verLogistica(Model model) {

        model.addAttribute("camiones", logisticaApiService.obtenerCamiones());
        model.addAttribute("entregas", logisticaApiService.obtenerEntregas());

        return "admin/logistica"; 
    }
}
