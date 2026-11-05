package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.LogisticaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;

@Slf4j
@Controller
@RequestMapping("/admin/logistica")
@RequiredArgsConstructor
public class LogisticaWebController {

    private final LogisticaService logisticaService;

    @Value("${service.logistica.url}")
    private String logisticaUrl;

    @GetMapping
    public String verLogistica(Model model) {
        var camiones = logisticaService.obtenerCamiones();
        var entregas = logisticaService.obtenerEntregas();
        model.addAttribute("logisticaWsUrl", logisticaUrl + "/ws");

        // 1. Calculamos los totales de forma dinámica
        long totalCamiones = camiones.size();

        long camionesDisponibles = camiones.stream()
                .filter(c -> Boolean.TRUE.equals(c.getEstaEnDeposito()))
                .count();

        long entregasActivas = entregas.stream()
                .filter(e -> "EN_TRASLADO".equals(e.getEstado())) // Ajusta según tu tipo de EstadoEntrega
                .count();

        // 2. Los pasamos al modelo para que la vista los lea
        model.addAttribute("camiones", camiones);
        model.addAttribute("entregas", entregas);
        model.addAttribute("totalCamiones", totalCamiones);
        model.addAttribute("camionesDisponibles", camionesDisponibles);
        model.addAttribute("entregasActivas", entregasActivas);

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




}