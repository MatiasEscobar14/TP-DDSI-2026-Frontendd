package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.IncentivosService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.util.function.Supplier;

@Controller
@RequiredArgsConstructor
public class IncentivosController {
    private final IncentivosService service;

    @GetMapping("/donante/mi-impacto")
    @PreAuthorize("hasAnyRole('DONANTE_HUMANO', 'DONANTE_JURIDICO')")
    public String impacto(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        if (perfil(usuario, model)) cargar(model, "metricas", "errorMetricas", () -> service.obtenerMetricas(usuario));
        return "donante/mi-impacto";
    }

    @GetMapping("/donante/misiones-{pestania:activas|disponibles|completadas}")
    @PreAuthorize("hasRole('DONANTE_HUMANO')")
    public String misiones(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model,
                           @PathVariable String pestania) {
        String vista = "misiones-" + pestania;
        EstadoMision estado = vista.endsWith("completadas") ? EstadoMision.COMPLETADA
                : vista.endsWith("disponibles") ? EstadoMision.DISPONIBLE : EstadoMision.EN_CURSO;
        model.addAttribute("pestania", vista.substring("misiones-".length()));
        if (perfil(usuario, model)) {
            cargar(model, "todasMisiones", "errorMisiones", () -> service.obtenerMisiones(usuario));
            cargar(model, "incentivosDonante", "errorCategoria", () -> service.obtenerDonante(usuario));
            if (model.getAttribute("todasMisiones") instanceof java.util.List<?> lista) {
                var todas = lista.stream().map(MisionResponse.class::cast).toList();
                model.addAttribute("misiones", todas.stream().filter(m -> m.estado() == estado).toList());
                if (model.getAttribute("incentivosDonante") instanceof DonanteIncentivosResponse d
                        && d.progresoCategoria() != null && d.progresoCategoria().misionesNecesarias() != null) {
                    var ids = d.progresoCategoria().misionesNecesarias().stream().map(DonanteIncentivosResponse.MisionRequerida::id).toList();
                    model.addAttribute("misionesCategoria", todas.stream().filter(m -> ids.contains(m.misionId())).toList());
                }
            }
            cargar(model, "insignias", "errorInsignias", () -> service.obtenerInsignias(usuario));
        }
        return "donante/" + vista;
    }

    private boolean perfil(UsuarioAutenticado u, Model model) {
        if (u == null || u.getDonanteId() == null) {
            model.addAttribute("perfilFaltante", true);
            return false;
        }
        return true;
    }

    static void cargar(Model model, String atributo, String error, Supplier<?> consulta) {
        try { model.addAttribute(atributo, consulta.get()); }
        catch (RuntimeException ex) {
            propagarSeguridad(ex);
            model.addAttribute(error, "No pudimos obtener estos datos de Incentivos. Volvé a intentar en unos minutos.");
        }
    }

    static void propagarSeguridad(RuntimeException ex) {
        if (ex instanceof WebClientResponseException respuesta
                && (respuesta.getStatusCode().value() == 401 || respuesta.getStatusCode().value() == 403)) throw ex;
    }
}
