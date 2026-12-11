package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.RecorridosChoferService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;

@Controller
@RequestMapping("/chofer")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CHOFER')")
public class ChoferController {
    private final RecorridosChoferService service;
    @GetMapping({"", "/recorridos"})
    public String recorridos(@RequestParam(defaultValue = "TODOS") String estado,
            @RequestParam(required = false) String rutaId, Model model, HttpSession session) {
        String filtro = Set.of("PLANIFICADA", "EN_CURSO", "FINALIZADA").contains(estado) ? estado : "TODOS";
        model.addAttribute("estadoSeleccionado", filtro);
        Map<String, String> tokens = new HashMap<>();
        try {
            var rutas = service.listar().stream().filter(r -> "TODOS".equals(filtro) || filtro.equals(r.estado())).toList();
            model.addAttribute("recorridos", rutas);
            rutas.stream().filter(r -> "PLANIFICADA".equals(r.estado())).forEach(r -> tokens.put(r.id(), service.token(r.id(), session)));
        } catch (WebClientResponseException.Unauthorized ex) { throw ex;
        } catch (RuntimeException ex) { model.addAttribute("errorRecorridos", mensaje(ex, false)); }
        if (rutaId != null && !rutaId.isBlank()) {
            try {
                var ruta = service.obtener(rutaId);
                model.addAttribute("recorrido", ruta);
                if ("PLANIFICADA".equals(ruta.estado())) tokens.put(ruta.id(), service.token(ruta.id(), session));
            } catch (WebClientResponseException.Unauthorized ex) { throw ex;
            } catch (RuntimeException ex) { model.addAttribute("errorDetalle", mensaje(ex, false)); }
        }
        model.addAttribute("tokensInicio", tokens);
        return "chofer/recorridos";
    }
    @PostMapping("/recorridos/{id}/iniciar")
    @PreAuthorize("hasRole('CHOFER') and hasAuthority('INICIAR_RUTA')")
    public String iniciar(@PathVariable String id, @RequestParam String token,
            @AuthenticationPrincipal UsuarioAutenticado usuario, HttpSession session, RedirectAttributes flash) {
        if (usuario == null || usuario.getUsername() == null) throw new org.springframework.security.access.AccessDeniedException("Sesión inválida");
        try {
            service.iniciar(id, usuario.getUsername(), token, session);
            flash.addFlashAttribute("exitoInicio", "Recorrido iniciado. La información se actualizó desde el servidor.");
        } catch (WebClientResponseException.Unauthorized ex) { throw ex;
        } catch (RuntimeException ex) { flash.addFlashAttribute("errorInicio", mensaje(ex, true)); }
        flash.addAttribute("rutaId", id);
        return "redirect:/chofer/recorridos#detalle";
    }
    private String mensaje(RuntimeException ex, boolean inicio) {
        if (ex instanceof WebClientResponseException respuesta) {
            int status = respuesta.getStatusCode().value();
            if (status == 403) return "No tenés autorización para acceder o iniciar este recorrido. Verificá su asignación y tus permisos.";
            if (status == 404) return "El recorrido solicitado no está disponible.";
            if (status == 409 || status == 400) {
                String body = respuesta.getResponseBodyAsString();
                if (!body.isBlank() && body.length() < 1000 && !body.stripLeading().startsWith("<")) return body;
                return "No se pudo iniciar el recorrido. Actualizá la información y revisá su estado.";
            }
        }
        if (ex instanceof IllegalArgumentException) return ex.getMessage();
        return inicio ? "No se pudo confirmar el inicio. Consultá el estado actualizado antes de repetir la operación: el servidor podría haberla recibido."
                : "No se pudo consultar el recorrido. Intentá actualizar la página más tarde.";
    }
    @PostMapping("/entregas/{id}/no-recibida")
    @PreAuthorize("hasRole('CHOFER') or hasAuthority('CONFIRMAR_RECEPCION_DONACION')")
    public String marcarNoRecibida(
            @PathVariable String id,
            @RequestParam String observacion,
            @RequestParam(required = false) String rutaId,
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            RedirectAttributes flash) {
        if (usuario == null || usuario.getUsername() == null) {
            throw new org.springframework.security.access.AccessDeniedException("Sesión inválida");
        }
        try {
            service.marcarNoRecibida(id, observacion, usuario.getUsername());
            flash.addFlashAttribute("exitoEntrega", "Entrega marcada como no recibida.");
        } catch (WebClientResponseException.Unauthorized ex) {
            throw ex;
        } catch (RuntimeException ex) {
            flash.addFlashAttribute("errorEntrega", mensaje(ex, false));
        }
        if (rutaId != null && !rutaId.isBlank()) {
            flash.addAttribute("rutaId", rutaId);
        }
        return "redirect:/chofer/recorridos#detalle";
    }
}
