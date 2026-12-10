package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.forms.NecesidadForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.error.ErrorResponseDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.exceptions.ValidationException;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.DonacionesService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.EntidadService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.SeguimientoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/entidad")
@RequiredArgsConstructor
public class EntidadController {

    private final EntidadService entidadService;
    private final DonacionesService donacionesService;
    private final SeguimientoService seguimientoService;

    @GetMapping("/donaciones-asignadas")
    @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAuthority('VER_DONACIONES_ASIGNADAS')")
    public String donacionesAsignadas(@ModelAttribute("filtro") DonacionFiltroDTO filtro,
                                      @AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        if (prepararEncabezado(usuario, model)) {
            model.addAttribute("donaciones", donacionesService.buscarDeEntidad(usuario.getEntidadId(), filtro));
            model.addAttribute("estados", EstadoDonacion.values());
            model.addAttribute("categorias", donacionesService.obtenerCategorias());
            model.addAttribute("subcategorias", donacionesService.obtenerSubCategorias(filtro.categoriaId()));
        }
        return "entidad/donaciones-asignadas";
    }

    @PostMapping("/donaciones-asignadas/{id}/confirmar-recepcion")
    @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAuthority('CONFIRMAR_RECEPCION_DONACION')")
    public String confirmarRecepcion(@PathVariable Long id, @RequestParam(name = "fotos", required = false) List<MultipartFile> fotos,
                                     @AuthenticationPrincipal UsuarioAutenticado usuario,
                                     RedirectAttributes redirectAttributes) {
        if (usuario.getEntidadId() == null) {
            return "redirect:/entidad/donaciones-asignadas";
        }
        try {
            entidadService.confirmarRecepcion(usuario.getEntidadId(), id, fotos, usuario.getUsername());
            redirectAttributes.addFlashAttribute("exito", "Se confirmó la recepción de la donación #" + id + ".");
        } catch (ValidationException ex) {
            redirectAttributes.addFlashAttribute("errorRecepcion", ex.getMessage());
        } catch (WebClientResponseException.BadRequest | WebClientResponseException.UnprocessableEntity ex) {
            redirectAttributes.addFlashAttribute("errorRecepcion", mensajeDelBackend(ex, "Las fotos no son válidas."));
        }
        return "redirect:/entidad/donaciones-asignadas";
    }

    @GetMapping("/registrar-necesidades")
    @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAuthority('REGISTRAR_NECESIDADES')")
    public String necesidades(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        prepararVistaNecesidades(usuario, model, new NecesidadForm());
        return "entidad/registrar-necesidades";
    }

    // Si el back rechaza el alta se vuelve a mostrar el formulario con lo ingresado y el motivo
    @PostMapping("/registrar-necesidades")
    @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAuthority('REGISTRAR_NECESIDADES')")
    public String registrarNecesidad(@ModelAttribute NecesidadForm necesidadForm,
                                     @AuthenticationPrincipal UsuarioAutenticado usuario,
                                     Model model, RedirectAttributes redirectAttributes) {
        if (usuario.getEntidadId() == null) {
            return "redirect:/entidad/registrar-necesidades";
        }
        try {
            entidadService.registrarNecesidad(usuario.getEntidadId(), necesidadForm);
            redirectAttributes.addFlashAttribute("exito", "Se registró la necesidad.");
            return "redirect:/entidad/registrar-necesidades";
        } catch (WebClientResponseException.BadRequest ex) {
            model.addAttribute("errorRegistro", mensajeDelBackend(ex, "La necesidad tiene datos inválidos."));
            prepararVistaNecesidades(usuario, model, necesidadForm);
            return "entidad/registrar-necesidades";
        }
    }

    @GetMapping("/seguimiento")
    @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA')")
    public String seguimiento(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("donacionesEnCamino", prepararEncabezado(usuario, model)
                ? seguimientoService.enCaminoDeEntidad(usuario.getEntidadId())
                : List.of());
        return "entidad/seguimiento";
    }

    private void prepararVistaNecesidades(UsuarioAutenticado usuario, Model model, NecesidadForm form) {
        if (prepararEncabezado(usuario, model)) {
            model.addAttribute("necesidadForm", form);
            model.addAttribute("necesidades", entidadService.obtenerNecesidades(usuario.getEntidadId()));
            model.addAttribute("categorias", donacionesService.obtenerCategorias());
            model.addAttribute("subcategorias", donacionesService.obtenerSubCategorias(null));
        }
    }

    private boolean prepararEncabezado(UsuarioAutenticado usuario, Model model) {
        if (usuario.getEntidadId() == null) {
            model.addAttribute("perfilFaltante", true);
            return false;
        }
        model.addAttribute("encabezado", entidadService.obtenerEncabezado(usuario.getEntidadId()));
        return true;
    }

    // Mismo criterio que AdminDonacionesController: si el cuerpo no tiene el formato esperado se usa un mensaje genérico
    private String mensajeDelBackend(WebClientResponseException ex, String mensajePorDefecto) {
        try {
            ErrorResponseDTO error = ex.getResponseBodyAs(ErrorResponseDTO.class);
            if (error != null && error.message() != null && !error.message().isBlank()) {
                return error.message();
            }
        } catch (RuntimeException e) {
            log.debug("No se pudo leer el cuerpo de error del backend", e);
        }
        return mensajePorDefecto;
    }
}
