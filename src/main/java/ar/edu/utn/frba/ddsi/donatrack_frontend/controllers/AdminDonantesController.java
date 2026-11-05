package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.error.ErrorResponseDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.AdminDonantesService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.AdminEncabezadoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequestMapping("/admin/donantes")
@RequiredArgsConstructor
public class AdminDonantesController {

    private final AdminDonantesService adminDonantesService;
    private final AdminEncabezadoService adminEncabezadoService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String listar(Model model) {
        prepararVista(model);
        return "admin/donantes";
    }

    @PostMapping("/importacion")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('IMPORTAR_DONANTES_CSV')")
    public String importarDonantesDesdeCsv(@RequestParam("archivo") MultipartFile archivoCsv,
                                           Model model,
                                           RedirectAttributes redirectAttributes) {
        if (archivoCsv == null || archivoCsv.isEmpty()) {
            model.addAttribute("errorImportacion", "El archivo CSV es obligatorio.");
            prepararVista(model);
            return "admin/donantes";
        }

        try {
            adminDonantesService.importarDonantesCsv(archivoCsv);
            redirectAttributes.addFlashAttribute("exito", "El archivo CSV se recibió correctamente y se inició la importación de donantes.");
            return "redirect:/admin/donantes";
        } catch (WebClientResponseException.BadRequest excepcionSolicitudInvalida) {
            model.addAttribute("errorImportacion", obtenerMensajeDelBackend(excepcionSolicitudInvalida));
            prepararVista(model);
            return "admin/donantes";
        }
    }

    private String obtenerMensajeDelBackend(WebClientResponseException excepcionBackend) {
        try {
            ErrorResponseDTO respuestaError = excepcionBackend.getResponseBodyAs(ErrorResponseDTO.class);
            if (respuestaError != null && respuestaError.message() != null && !respuestaError.message().isBlank()) {
                return respuestaError.message();
            }
        } catch (RuntimeException excepcionLecturaCuerpo) {
            log.debug("No se pudo leer el cuerpo de error del backend", excepcionLecturaCuerpo);
        }
        return "El archivo enviado no tiene un formato válido.";
    }

    private void prepararVista(Model model) {
        model.addAttribute("estadisticas", adminEncabezadoService.obtenerEstadisticas());
        model.addAttribute("actividadMensual", adminEncabezadoService.obtenerActividadMensual());
        model.addAttribute("camionesActivos", adminEncabezadoService.obtenerCamionesActivos());
    }
}
