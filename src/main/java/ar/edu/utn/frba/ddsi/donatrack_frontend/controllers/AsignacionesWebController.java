package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.MatchmakingApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/asignaciones")
@RequiredArgsConstructor
public class AsignacionesWebController {

    private final MatchmakingApiClient matchmakingApiClient;

    @GetMapping
    public String verAsignaciones(@RequestParam(required = false) Long idDonacion, Model model) {
        // Si el usuario pasa una donación por parámetro, buscamos su resultado de matchmaking
        if (idDonacion != null) {
            model.addAttribute("resultado", matchmakingApiClient.obtenerResultados(idDonacion));
        }
        return "admin/asignaciones";
    }
}