package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.forms.DonacionForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.error.ErrorResponseDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.AdminDonacionesService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.AdminEncabezadoService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.DonacionesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Slf4j
@Controller
@RequestMapping("/admin/donaciones")
@RequiredArgsConstructor
public class AdminDonacionesController {

    private final AdminDonacionesService adminDonacionesService;
    private final AdminEncabezadoService adminEncabezadoService;
    private final DonacionesService donacionesService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String listar(
            @ModelAttribute("filtro") DonacionFiltroDTO filtro,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Model model) {
        prepararVista(model, filtro, new DonacionForm(), page, size);
        return "admin/donaciones";
    }

    // Si el back rechaza la carga se vuelve a mostrar el formulario con lo ingresado (salvo las fotos)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('REGISTRAR_DONACIONES_EN_DEPOSITO')")
    public String registrar(@ModelAttribute DonacionForm donacionForm, Model model, RedirectAttributes redirectAttributes) {
        try {
            RegistroDonacionDTO registro = adminDonacionesService.registrar(donacionForm);
            int cantidad = registro.donaciones() != null ? registro.donaciones().size() : 0;
            redirectAttributes.addFlashAttribute("exito", cantidad == 1
                    ? "Se registró 1 donación."
                    : "Se registraron " + cantidad + " donaciones, separadas por subcategoría y vencimiento.");
            return "redirect:/admin/donaciones";
        } catch (WebClientResponseException.BadRequest | WebClientResponseException.NotFound ex) {
            model.addAttribute("errorRegistro", mensajeDelBackend(ex));
            prepararVista(model, new DonacionFiltroDTO(null, null, null, null, null, null), donacionForm, 0, 10);
            return "admin/donaciones";
        }
    }

    @PostMapping("/{id}/vencida")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('ACTUALIZAR_ESTADO_DONACIONES')")
    public String marcarVencida(@PathVariable Long id, @RequestParam(required = false) String observacion,
                                RedirectAttributes redirectAttributes) {
        try {
            adminDonacionesService.marcarVencida(id, observacion);
            redirectAttributes.addFlashAttribute("exito", "La donación #" + id + " se marcó como vencida.");
        } catch (WebClientResponseException.BadRequest ex) {
            redirectAttributes.addFlashAttribute("errorGestion", mensajeDelBackend(ex));
        }
        return "redirect:/admin/donaciones";
    }

    // Mismo criterio que GlobalExceptionHandler: si el cuerpo no tiene el formato esperado se usa un mensaje genérico
    private String mensajeDelBackend(WebClientResponseException ex) {
        try {
            ErrorResponseDTO error = ex.getResponseBodyAs(ErrorResponseDTO.class);
            if (error != null && error.message() != null && !error.message().isBlank()) {
                return error.message();
            }
        } catch (RuntimeException e) {
            log.debug("No se pudo leer el cuerpo de error del backend", e);
        }
        return "La solicitud tiene datos inválidos.";
    }

    private void prepararVista(Model model, DonacionFiltroDTO filtro, DonacionForm donacionForm, int page, int size) {
        PaginaDonacionesDTO pagina = donacionesService.buscarPagina(filtro, page, size);

        model.addAttribute("filtro", filtro);
        model.addAttribute("donacionForm", donacionForm);
        model.addAttribute("pagina", pagina);
        model.addAttribute("estadisticas", adminEncabezadoService.obtenerEstadisticas());
        model.addAttribute("actividadMensual", adminEncabezadoService.obtenerActividadMensual());
        model.addAttribute("camionesActivos", adminEncabezadoService.obtenerCamionesActivos());
        model.addAttribute("donaciones", donacionesService.mapearDetallesConDonanteYRecepcion(pagina));
        model.addAttribute("estados", EstadoDonacion.values());
        model.addAttribute("categorias", donacionesService.obtenerCategorias());
        model.addAttribute("subcategorias", donacionesService.obtenerSubCategorias(null));
        model.addAttribute("unidades", Unidad.values());
        model.addAttribute("donantesHumanos", adminDonacionesService.obtenerDonantesHumanos());
        model.addAttribute("donantesJuridicos", adminDonacionesService.obtenerDonantesJuridicos());
    }
}