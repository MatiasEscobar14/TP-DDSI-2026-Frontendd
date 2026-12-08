package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.IncentivosService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(assignableTypes = {DonanteController.class, IncentivosController.class})
@RequiredArgsConstructor
public class IncentivosEncabezadoAdvice {
    private final IncentivosService service;
    @ModelAttribute
    public void categoria(@AuthenticationPrincipal UsuarioAutenticado usuario, HttpServletRequest request, Model model) {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        if (!"GET".equals(request.getMethod()) || ruta.startsWith("/donante/misiones-")
                || usuario == null || usuario.getDonanteId() == null) return;
        if (usuario.getRol() != ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO.DONANTE_HUMANO
                && usuario.getRol() != ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO.DONANTE_JURIDICO) return;
        IncentivosController.cargar(model, "incentivosDonante", "errorCategoria", () -> service.obtenerDonante(usuario));
    }
}
