package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms.CambioContraseniaForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms.RegistroEntidadForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms.RegistroPersonaFisicaForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms.RegistroPersonaJuridicaForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAuthenticationToken;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/auth/login")
    public String loginPage(Authentication authentication, Model model) {
        if (authentication instanceof UsuarioAuthenticationToken userAuth && userAuth.isAuthenticated()) {
            UsuarioAutenticado principal = userAuth.getPrincipal();
            if (principal != null) {
                return "redirect:" + authService.obtenerUrlRedireccionPorRol(principal.getRol());
            }
        }
        return "auth/login";
    }

    @GetMapping("/panel")
    public String irAlPanel(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return "redirect:" + authService.obtenerUrlRedireccionPorRol(usuario.getRol());
    }

    @PostMapping("/auth/login")
    public String procesarLogin(@RequestParam("username") String username,
                                @RequestParam("password") String password,
                                HttpServletRequest request,
                                Model model) {
        try {
            String redirectUrl = authService.iniciarSesion(username, password, request);
            return "redirect:" + redirectUrl;
        } catch (Exception ex) {
            log.warn("Fallo al iniciar sesión para el usuario {}: {}", username, ex.getMessage());
            model.addAttribute("error", "Credenciales incorrectas o usuario no encontrado.");
            model.addAttribute("usernamePrevio", username);
            return "auth/login";
        }
    }

    @GetMapping("/auth/logout")
    public String procesarLogout(HttpServletRequest request) {
        authService.cerrarSesion(request);
        return "redirect:/auth/login?logout=true";
    }

    @GetMapping("/auth/cambiar-contrasenia")
    public String cambiarContraseniaPage(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new CambioContraseniaForm());
        }
        return "auth/cambiar-contrasenia";
    }

    @PostMapping("/auth/cambiar-contrasenia")
    public String procesarCambioContrasenia(@ModelAttribute("form") CambioContraseniaForm form,
                                            @AuthenticationPrincipal UsuarioAutenticado usuario,
                                            RedirectAttributes redirectAttributes,
                                            Model model) {
        try {
            authService.cambiarContrasenia(form, usuario);
            redirectAttributes.addFlashAttribute("exitoContrasenia", "Tu contraseña se actualizó correctamente.");
            return "redirect:/";
        } catch (Exception ex) {
            log.warn("Error al cambiar contraseña para el usuario {}: {}",
                    usuario != null ? usuario.getUsername() : "desconocido", ex.getMessage());
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("form", new CambioContraseniaForm());
            return "auth/cambiar-contrasenia";
        }
    }

    @GetMapping("/auth/registrar")
    public String registrarHome() {
        return "auth/registrar";
    }

    @GetMapping("/auth/registrar-donante")
    public String registrarDonanteSelector() {
        return "auth/registrar-donante";
    }

    @GetMapping("/auth/registrar-persona-fisica")
    public String registroPersonaFisicaPage(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegistroPersonaFisicaForm());
        }
        return "auth/registrar-persona-fisica";
    }

    @PostMapping("/auth/registrar-persona-fisica")
    public String procesarRegistroPersonaFisica(@ModelAttribute("form") RegistroPersonaFisicaForm form,
                                                @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                                HttpServletRequest request,
                                                RedirectAttributes redirectAttributes,
                                                Model model) {
        try {
            if (esAdministrador(usuarioAutenticado)) {
                authService.registrarPersonaFisicaPresencialmente(form);
                redirectAttributes.addFlashAttribute("exito", "El donante se registró correctamente y se enviaron sus credenciales de acceso.");
                return "redirect:/admin/donantes";
            }
            String redirectUrl = authService.registrarPersonaFisica(form, request);
            return "redirect:" + redirectUrl;
        } catch (Exception ex) {
            log.error("Error al registrar persona física: {}", ex.getMessage());
            model.addAttribute("error", "No se pudo completar el registro: " + ex.getMessage());
            model.addAttribute("form", form);
            return "auth/registrar-persona-fisica";
        }
    }

    @GetMapping("/auth/registrar-persona-juridica")
    public String registroPersonaJuridicaPage(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegistroPersonaJuridicaForm());
        }
        return "auth/registrar-persona-juridica";
    }

    @PostMapping("/auth/registrar-persona-juridica")
    public String procesarRegistroPersonaJuridica(@ModelAttribute("form") RegistroPersonaJuridicaForm form,
                                                  @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                                  HttpServletRequest request,
                                                  RedirectAttributes redirectAttributes,
                                                  Model model) {
        try {
            if (esAdministrador(usuarioAutenticado)) {
                authService.registrarPersonaJuridicaPresencialmente(form);
                redirectAttributes.addFlashAttribute("exito", "El donante se registró correctamente y se enviaron sus credenciales de acceso.");
                return "redirect:/admin/donantes";
            }
            String redirectUrl = authService.registrarPersonaJuridica(form, request);
            return "redirect:" + redirectUrl;
        } catch (Exception ex) {
            log.error("Error al registrar persona jurídica: {}", ex.getMessage());
            model.addAttribute("error", "No se pudo completar el registro: " + ex.getMessage());
            model.addAttribute("form", form);
            return "auth/registrar-persona-juridica";
        }
    }

    @GetMapping("/auth/registrar-entidad")
    public String registroEntidadPage(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegistroEntidadForm());
        }
        return "auth/registrar-entidad";
    }

    @PostMapping("/auth/registrar-entidad")
    public String procesarRegistroEntidad(@ModelAttribute("form") RegistroEntidadForm form,
                                          HttpServletRequest request,
                                          Model model) {
        try {
            String redirectUrl = authService.registrarEntidad(form, request);
            return "redirect:" + redirectUrl;
        } catch (Exception ex) {
            log.error("Error al registrar entidad beneficiaria: {}", ex.getMessage());
            model.addAttribute("error", "No se pudo completar el registro: " + ex.getMessage());
            model.addAttribute("form", form);
            return "auth/registrar-entidad";
        }
    }

    private boolean esAdministrador(UsuarioAutenticado usuarioAutenticado) {
        return usuarioAutenticado != null && usuarioAutenticado.getRol() == RolDTO.ADMIN;
    }
}
