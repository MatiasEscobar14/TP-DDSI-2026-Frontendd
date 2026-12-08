package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.LogisticaAdministracionService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.DonacionesLogisticaApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionFormulario;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.util.List;

@Controller
@RequestMapping("/admin/logistica")
@RequiredArgsConstructor
public class LogisticaAdministracionController {
    private final LogisticaAdministracionService service;
    @PostMapping("/camiones/guardar")
    public String guardar(@RequestParam(defaultValue = "") String id, @ModelAttribute CamionFormulario camionFormulario,
                          BindingResult errores, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            flash.addFlashAttribute("errorOperacion", "Revisá los valores numéricos del camión.");
            flash.addFlashAttribute("camionFormulario", camionFormulario); flash.addFlashAttribute("editarCamionId", id);
            return "redirect:/admin/logistica#camiones";
        }
        String resultado = operar(() -> service.guardarCamion(id, camionFormulario), flash, "Camión guardado.", "camiones");
        if (flash.getFlashAttributes().containsKey("errorOperacion")) {
            flash.addFlashAttribute("camionFormulario", camionFormulario); flash.addFlashAttribute("editarCamionId", id);
        }
        return resultado;
    }
    @PostMapping("/camiones/{id}/eliminar")
    public String eliminar(@PathVariable String id, RedirectAttributes flash) {
        return operar(() -> service.eliminar(id), flash, "Camión eliminado.", "camiones");
    }
    @PostMapping("/camiones/{id}/conductor")
    public String conductor(@PathVariable String id, @RequestParam String usuarioResponsable, RedirectAttributes flash) {
        return operar(() -> service.conductor(id, usuarioResponsable), flash, "Conductor asignado.", "camiones");
    }
    @PostMapping("/camiones/{id}/regreso-deposito")
    public String regreso(@PathVariable String id, RedirectAttributes flash) {
        return operar(() -> service.regreso(id), flash, "Regreso al depósito registrado.", "camiones");
    }
    @PostMapping("/donaciones/{id}/medidas")
    public String medir(@PathVariable Long id, @ModelAttribute DonacionesLogisticaApiClient.Medidas medidas,
                        BindingResult errores, RedirectAttributes flash) {
        if (errores.hasErrors()) { flash.addFlashAttribute("errorOperacion", "Revisá el peso y el volumen ingresados."); return "redirect:/admin/logistica#planificacion"; }
        return operar(() -> service.medir(id, medidas), flash, "Medidas guardadas.", "planificacion");
    }
    @PostMapping("/planificaciones")
    public String ejecutar(@RequestParam String token, @RequestParam String modo,
            @RequestParam(required = false) List<Long> donacionIds, @RequestParam(required = false) List<String> camionIds,
            HttpSession session, RedirectAttributes flash) {
        try {
            String id = service.ejecutar(session, token, modo, donacionIds, camionIds);
            flash.addAttribute("ejecucionId", id);
        } catch (WebClientResponseException.Unauthorized | WebClientResponseException.Forbidden ex) { throw ex;
        } catch (RuntimeException ex) { flash.addFlashAttribute("errorOperacion", mensaje(ex)); }
        return "redirect:/admin/logistica#planificacion";
    }
    @PostMapping("/planificaciones/recuperar")
    public String recuperar(@RequestParam String ejecucionId, @RequestParam boolean confirmada,
                            HttpSession session, RedirectAttributes flash) {
        return operar(() -> {
            if (!confirmada) throw new IllegalArgumentException("Confirmá que el identificador corresponde al envío pendiente.");
            service.vincularRecuperada(ejecucionId, session);
        }, flash, "Ejecución recuperada. Se consultará su estado sin reenviarla.", "planificacion");
    }

    @PostMapping("/planificaciones/{requestId}/consultar-resultado")
    public String consultarOptimizador(@PathVariable String requestId, @RequestParam String ejecucionId, RedirectAttributes flash) {
        flash.addAttribute("ejecucionId", ejecucionId);
        return operar(() -> service.consultarResultadoOptimizador(requestId), flash,
                "Consulta enviada al optimizador. Se muestra el estado registrado por el backend; si sigue procesando, la solicitud permanece pendiente.", "planificacion");
    }

    @GetMapping("/ejecuciones/{id}")
    public String consultar(@PathVariable String id, HttpSession session, Model model) {
        model.addAttribute("detallePlanificacion", service.consultar(id, session));
        return "admin/logistica-fragments :: resultado";
    }
    private String operar(Runnable accion, RedirectAttributes flash, String mensaje, String seccion) {
        try { accion.run(); flash.addFlashAttribute("exitoOperacion", mensaje);
        } catch (WebClientResponseException.Unauthorized | WebClientResponseException.Forbidden ex) { throw ex;
        } catch (RuntimeException ex) { flash.addFlashAttribute("errorOperacion", mensaje(ex)); }
        return "redirect:/admin/logistica#" + seccion;
    }
    private String mensaje(RuntimeException ex) {
        if (ex instanceof WebClientResponseException respuesta && respuesta.getStatusCode().is4xxClientError()) {
            String body = respuesta.getResponseBodyAsString();
            if (body != null && !body.isBlank() && body.length() < 1500 && !body.stripLeading().startsWith("<")) return body;
            return "El servidor rechazó la operación (" + respuesta.getStatusCode().value() + "). Actualizá los datos y revisá los valores ingresados.";
        }
        if (ex instanceof IllegalArgumentException || (ex instanceof IllegalStateException && ex.getCause() == null)) return ex.getMessage();
        return "No se pudo confirmar la operación. Actualizá los datos antes de repetirla: el servidor podría haberla recibido.";
    }
}
