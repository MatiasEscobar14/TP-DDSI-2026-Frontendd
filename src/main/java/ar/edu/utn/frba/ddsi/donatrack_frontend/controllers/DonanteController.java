package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.DonacionesService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.DonanteService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.NotificacionService;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.SeguimientoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/donante")
@RequiredArgsConstructor
public class DonanteController {

    private static final int CANTIDAD_NOTIFICACIONES_RECIENTES = 5;

    private final DonanteService donanteService;
    private final DonacionesService donacionesService;
    private final NotificacionService notificacionService;
    private final SeguimientoService seguimientoService;

    @GetMapping("/donaciones")
    @PreAuthorize("hasAnyRole('DONANTE_HUMANO', 'DONANTE_JURIDICO') and hasAuthority('FILTRAR_DONACIONES_PROPIAS')")
    public String misDonaciones(@ModelAttribute("filtro") DonacionFiltroDTO filtro,
                                @AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        if (prepararEncabezado(usuario, model)) {
            model.addAttribute("donaciones",
                    donacionesService.buscarDelDonante(usuario.getRol(), usuario.getDonanteId(), filtro));
            model.addAttribute("estados", EstadoDonacion.values());
            model.addAttribute("categorias", donacionesService.obtenerCategorias());
            model.addAttribute("subcategorias", donacionesService.obtenerSubCategorias(filtro.categoriaId()));
        }
        // Las notificaciones son del usuario (no del perfil de donante), asi que se muestran aunque falte el perfil
        model.addAttribute("notificaciones", notificacionService.obtenerRecientes(CANTIDAD_NOTIFICACIONES_RECIENTES));
        return "donante/donaciones";
    }

    @GetMapping("/organizaciones")
    @PreAuthorize("hasAnyRole('DONANTE_HUMANO', 'DONANTE_JURIDICO') and hasAuthority('VER_ENTIDADES_BENEFICIARIAS')")
    public String organizaciones(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        if (prepararEncabezado(usuario, model)) {
            model.addAttribute("organizaciones", donanteService.obtenerOrganizaciones());
        }
        return "donante/organizaciones";
    }

    @GetMapping("/seguimiento")
    @PreAuthorize("hasAnyRole('DONANTE_HUMANO', 'DONANTE_JURIDICO')")
    public String seguimiento(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("donacionesEnCamino", prepararEncabezado(usuario, model)
                ? seguimientoService.enCaminoDelDonante(usuario.getRol(), usuario.getDonanteId())
                : List.of());
        return "donante/seguimiento";
    }

    private boolean prepararEncabezado(UsuarioAutenticado usuario, Model model) {
        if (usuario.getDonanteId() == null) {
            model.addAttribute("perfilFaltante", true);
            return false;
        }
        model.addAttribute("encabezado", donanteService.obtenerEncabezado(usuario.getRol(), usuario.getDonanteId()));
        return true;
    }
}
