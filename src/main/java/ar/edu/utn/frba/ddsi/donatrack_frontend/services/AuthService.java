package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.autenticacion.AutenticacionApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.PersonasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.AuthResponseDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.CambioContraseniaRequestDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.LoginRequestDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RegistroUsuarioDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms.CambioContraseniaForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms.RegistroEntidadForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms.RegistroPersonaFisicaForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms.RegistroPersonaJuridicaForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.PersonaJuridicaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.ContactoDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.PersonaJuridicaCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.error.ErrorResponseDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.geocodificacion.CoordenadasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.JwtClaimsReader;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAuthenticationToken;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AutenticacionApiClient autenticacionApiClient;
    private final PersonasApiClient personasApiClient;
    private final JwtClaimsReader jwtClaimsReader;
    private final GeocodificacionService geocodificacionService;

    public String iniciarSesion(String username, String password, HttpServletRequest request) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("El usuario y la contraseña no pueden estar vacíos");
        }

        LoginRequestDTO peticion = LoginRequestDTO.builder()
                .nombreDeUsuario(username.trim())
                .contrasenia(password)
                .build();

        AuthResponseDTO respuesta = autenticacionApiClient.login(peticion);
        establecerSesionSpringSecurity(respuesta, buscarIdPerfil(respuesta), request);

        return obtenerUrlRedireccionPorRol(respuesta.getRol());
    }

    public String registrarPersonaFisica(RegistroPersonaFisicaForm form, HttpServletRequest request) {
        validarPasswords(form.getPassword(), form.getConfirmarPassword());
        PersonaHumanaCreateDTO personaDTO = construirPersonaHumanaCreateDTO(form);

        RegistroUsuarioDTO registroUsuario = RegistroUsuarioDTO.builder()
                .nombreDeUsuario(form.getEmail().trim())
                .contrasenia(form.getPassword())
                .rol(RolDTO.DONANTE_HUMANO)
                .build();

        AuthResponseDTO authRespuesta = autenticacionApiClient.registrar(registroUsuario);
        PersonaHumanaDTO persona = crearPerfilODeshacer(authRespuesta,
                () -> personasApiClient.crearPersonaHumana(personaDTO, authRespuesta.getAccessToken()));

        establecerSesionSpringSecurity(authRespuesta, persona.id(), request);
        return obtenerUrlRedireccionPorRol(authRespuesta.getRol());
    }

    public void registrarPersonaFisicaPresencialmente(RegistroPersonaFisicaForm form) {
        PersonaHumanaCreateDTO personaDTO = construirPersonaHumanaCreateDTO(form);
        try {
            personasApiClient.registrarPersonaHumanaPresencialmente(personaDTO);
        } catch (RuntimeException excepcionAlta) {
            throw new IllegalStateException(mensajeDelAlta(excepcionAlta), excepcionAlta);
        }
    }

    public String registrarPersonaJuridica(RegistroPersonaJuridicaForm form, HttpServletRequest request) {
        validarPasswords(form.getPassword(), form.getConfirmarPassword());
        PersonaJuridicaCreateDTO personaJuridicaDTO = construirPersonaJuridicaCreateDTO(form);

        RegistroUsuarioDTO registroUsuario = RegistroUsuarioDTO.builder()
                .nombreDeUsuario(form.getEmail().trim())
                .contrasenia(form.getPassword())
                .rol(RolDTO.DONANTE_JURIDICO)
                .build();

        AuthResponseDTO authRespuesta = autenticacionApiClient.registrar(registroUsuario);
        PersonaJuridicaDTO persona = crearPerfilODeshacer(authRespuesta,
                () -> personasApiClient.crearPersonaJuridica(personaJuridicaDTO, authRespuesta.getAccessToken()));

        establecerSesionSpringSecurity(authRespuesta, persona.id(), request);
        return obtenerUrlRedireccionPorRol(authRespuesta.getRol());
    }

    public void registrarPersonaJuridicaPresencialmente(RegistroPersonaJuridicaForm form) {
        PersonaJuridicaCreateDTO personaJuridicaDTO = construirPersonaJuridicaCreateDTO(form);
        try {
            personasApiClient.registrarPersonaJuridicaPresencialmente(personaJuridicaDTO);
        } catch (RuntimeException excepcionAlta) {
            throw new IllegalStateException(mensajeDelAlta(excepcionAlta), excepcionAlta);
        }
    }

    private PersonaHumanaCreateDTO construirPersonaHumanaCreateDTO(RegistroPersonaFisicaForm form) {
        validarEmail(form.getEmail());

        if (form.getNombre() == null || form.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (form.getApellido() == null || form.getApellido().isBlank()) {
            throw new IllegalArgumentException("El apellido es obligatorio");
        }
        if (form.getFechaNacimiento() == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria");
        }
        if (form.getDni() == null || form.getDni().isBlank()) {
            throw new IllegalArgumentException("El número de documento es obligatorio");
        }
        if (form.getGenero() == null || form.getGenero().isBlank()) {
            throw new IllegalArgumentException("El género es obligatorio");
        }

        String tipoDoc = form.getTipoDocumento() != null && !form.getTipoDocumento().isBlank()
                ? form.getTipoDocumento().trim().toUpperCase()
                : "DNI";

        String generoNormalizado = normalizarGenero(form.getGenero());

        List<ContactoDTO> contactos = construirContactosDonante(
                form.getEmail(),
                form.getTelefono(),
                form.getWhatsapp(),
                form.getMetodoContacto()
        );

        return new PersonaHumanaCreateDTO(
                form.getNombre().trim(),
                form.getApellido().trim(),
                form.getFechaNacimiento(),
                tipoDoc,
                form.getDni().trim(),
                generoNormalizado,
                contactos
        );
    }

    private PersonaJuridicaCreateDTO construirPersonaJuridicaCreateDTO(RegistroPersonaJuridicaForm form) {
        validarEmail(form.getEmail());

        if (form.getRazonSocial() == null || form.getRazonSocial().isBlank()) {
            throw new IllegalArgumentException("La razón social es obligatoria");
        }
        if (form.getTipoOrganizacion() == null || form.getTipoOrganizacion().isBlank()) {
            throw new IllegalArgumentException("El tipo de organización es obligatorio");
        }
        if (form.getRubro() == null || form.getRubro().isBlank()) {
            throw new IllegalArgumentException("El rubro es obligatorio");
        }
        if (form.getNroDocumento() == null || form.getNroDocumento().isBlank()) {
            throw new IllegalArgumentException("El número de documento (CUIT) es obligatorio");
        }
        if (form.getRepresentanteNombre() == null || form.getRepresentanteNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del representante es obligatorio");
        }
        if (form.getRepresentanteApellido() == null || form.getRepresentanteApellido().isBlank()) {
            throw new IllegalArgumentException("El apellido del representante es obligatorio");
        }
        if (form.getRepresentanteCargo() == null || form.getRepresentanteCargo().isBlank()) {
            throw new IllegalArgumentException("El cargo del representante es obligatorio");
        }
        if (form.getRepresentanteTelefono() == null || form.getRepresentanteTelefono().isBlank()) {
            throw new IllegalArgumentException("El teléfono del representante es obligatorio");
        }

        String tipoDoc = form.getTipoDocumento() != null && !form.getTipoDocumento().isBlank()
                ? form.getTipoDocumento().trim().toUpperCase()
                : "CUIT";

        String tipoOrg = normalizarTipoOrg(form.getTipoOrganizacion());
        String rubro = normalizarRubro(form.getRubro());

        List<ContactoDTO> contactos = construirContactosDonante(
                form.getEmail(),
                form.getTelefono(),
                form.getWhatsapp(),
                form.getMetodoContacto()
        );

        RepresentanteDTO representante = new RepresentanteDTO(
                form.getRepresentanteNombre().trim(),
                form.getRepresentanteApellido().trim(),
                form.getRepresentanteCargo().trim(),
                form.getRepresentanteTelefono().trim()
        );

        return new PersonaJuridicaCreateDTO(
                form.getRazonSocial().trim(),
                tipoOrg,
                rubro,
                tipoDoc,
                form.getNroDocumento().trim(),
                contactos,
                List.of(representante)
        );
    }

    private List<ContactoDTO> construirContactosDonante(String email,
                                                        String telefono,
                                                        String whatsapp,
                                                        String metodoContacto) {
        List<ContactoDTO> contactos = new ArrayList<>();
        boolean contactoSms = ("SMS".equalsIgnoreCase(metodoContacto) || "TELEFONO".equalsIgnoreCase(metodoContacto))
                && telefono != null && !telefono.isBlank();
        boolean contactoWa = "WHATSAPP".equalsIgnoreCase(metodoContacto)
                && whatsapp != null && !whatsapp.isBlank();
        boolean contactoCorreo = !contactoSms && !contactoWa;

        contactos.add(new ContactoDTO(email.trim(), "CORREO", contactoCorreo));
        if (telefono != null && !telefono.isBlank()) {
            contactos.add(new ContactoDTO(telefono.trim(), "SMS", contactoSms));
        }
        if (whatsapp != null && !whatsapp.isBlank()) {
            contactos.add(new ContactoDTO(whatsapp.trim(), "WHATSAPP", contactoWa));
        }
        return contactos;
    }

    public String registrarEntidad(RegistroEntidadForm form, HttpServletRequest request) {
        validarPasswords(form.getPassword(), form.getConfirmarPassword());
        validarEmail(form.getEmail());

        if (form.getNombreOrganizacion() == null || form.getNombreOrganizacion().isBlank()) {
            throw new IllegalArgumentException("El nombre de la organización es obligatorio");
        }
        if (form.getPais() == null || form.getPais().isBlank()) {
            throw new IllegalArgumentException("El país es obligatorio");
        }
        if (form.getProvincia() == null || form.getProvincia().isBlank()) {
            throw new IllegalArgumentException("La provincia es obligatoria");
        }
        if (form.getCiudad() == null || form.getCiudad().isBlank()) {
            throw new IllegalArgumentException("La ciudad es obligatoria");
        }
        if (form.getCodigoPostal() == null || form.getCodigoPostal().isBlank()) {
            throw new IllegalArgumentException("El código postal es obligatorio");
        }
        if (form.getDireccion() == null || form.getDireccion().isBlank()) {
            throw new IllegalArgumentException("La dirección es obligatoria");
        }

        CoordenadasDTO coordenadasObtenidas = geocodificacionService.obtenerCoordenadas(
                form.getDireccion(),
                form.getCiudad(),
                form.getProvincia(),
                form.getPais()
        );

        UbicacionDTO ubicacion = new UbicacionDTO(
                form.getPais().trim(),
                form.getProvincia().trim(),
                form.getCiudad().trim(),
                form.getCodigoPostal().trim(),
                form.getDireccion().trim(),
                coordenadasObtenidas.latitud(),
                coordenadasObtenidas.longitud()
        );

        List<ContactoDTO> contactos = new ArrayList<>();
        contactos.add(new ContactoDTO(form.getEmail().trim(), "CORREO", true));
        if (form.getSms() != null && !form.getSms().isBlank()) {
            contactos.add(new ContactoDTO(form.getSms().trim(), "SMS", false));
        }
        if (form.getWhatsapp() != null && !form.getWhatsapp().isBlank()) {
            contactos.add(new ContactoDTO(form.getWhatsapp().trim(), "WHATSAPP", false));
        }

        EntidadCreateDTO entidadDTO = new EntidadCreateDTO(
                form.getNombreOrganizacion().trim(),
                ubicacion,
                contactos
        );

        RegistroUsuarioDTO registroUsuario = RegistroUsuarioDTO.builder()
                .nombreDeUsuario(form.getEmail().trim())
                .contrasenia(form.getPassword())
                .rol(RolDTO.ENTIDAD_BENEFICIARIA)
                .build();

        AuthResponseDTO authRespuesta = autenticacionApiClient.registrar(registroUsuario);
        EntidadBeneficiariaDTO entidad = crearPerfilODeshacer(authRespuesta,
                () -> personasApiClient.crearEntidadBeneficiaria(entidadDTO, authRespuesta.getAccessToken()));

        establecerSesionSpringSecurity(authRespuesta, entidad.id(), request);
        return obtenerUrlRedireccionPorRol(authRespuesta.getRol());
    }

    public void cambiarContrasenia(CambioContraseniaForm form, UsuarioAutenticado usuario) {
        if (usuario == null || usuario.getAccessToken() == null || usuario.getAccessToken().isBlank()) {
            throw new IllegalArgumentException("Tu sesión expiró. Por favor, volvé a iniciar sesión.");
        }
        if (form.getContraseniaActual() == null || form.getContraseniaActual().isBlank()) {
            throw new IllegalArgumentException("La contraseña actual es obligatoria");
        }

        validarPasswords(form.getNuevaContrasenia(), form.getConfirmarNuevaContrasenia());

        if (form.getContraseniaActual().equals(form.getNuevaContrasenia())) {
            throw new IllegalArgumentException("La nueva contraseña debe ser distinta a la actual");
        }

        CambioContraseniaRequestDTO peticion = CambioContraseniaRequestDTO.builder()
                .contraseniaActual(form.getContraseniaActual())
                .nuevaContrasenia(form.getNuevaContrasenia())
                .build();

        try {
            autenticacionApiClient.cambiarContrasenia(peticion, usuario.getAccessToken());
        } catch (WebClientResponseException.Unauthorized ex) {
            throw new IllegalArgumentException("La contraseña actual ingresada es incorrecta");
        } catch (WebClientResponseException.BadRequest ex) {
            throw new IllegalArgumentException(extraerMensajeErrorAuth(ex, "Los datos ingresados no son válidos"));
        } catch (WebClientException ex) {
            throw new IllegalStateException("No pudimos actualizar tu contraseña en este momento. Intentá nuevamente.", ex);
        }
    }

    public void cerrarSesion(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public String obtenerUrlRedireccionPorRol(RolDTO rol) {
        if (rol == null) {
            return "/donante/donaciones";
        }
        return switch (rol) {
            case ADMIN -> "/admin/donaciones";
            case CHOFER -> "/chofer/recorridos";
            case ENTIDAD_BENEFICIARIA -> "/entidad/donaciones-asignadas";
            case DONANTE, DONANTE_HUMANO, DONANTE_JURIDICO -> "/donante/donaciones";
        };
    }

    private String extraerMensajeErrorAuth(WebClientResponseException ex, String porDefecto) {
        try {
            Map<?, ?> body = ex.getResponseBodyAs(Map.class);
            if (body != null && body.get("error") instanceof String errorMsg && !errorMsg.isBlank()) {
                return errorMsg;
            }
        } catch (RuntimeException ignored) {
        }
        return porDefecto;
    }

    private <T> T crearPerfilODeshacer(AuthResponseDTO usuario, Supplier<T> alta) {
        try {
            return alta.get();
        } catch (RuntimeException ex) {
            log.warn("Falló el alta en donaciones-service para {}: {}", usuario.getNombreDeUsuario(), ex.getMessage());
            try {
                autenticacionApiClient.eliminarUsuario(usuario.getUsuarioId(), usuario.getAccessToken());
            } catch (RuntimeException errorAlDeshacer) {
                log.error("No se pudo eliminar el usuario {} tras el alta fallida", usuario.getNombreDeUsuario(), errorAlDeshacer);
            }
            throw new IllegalStateException(mensajeDelAlta(ex), ex);
        }
    }

    private String mensajeDelAlta(RuntimeException ex) {
        if (ex instanceof WebClientResponseException.BadRequest badRequest) {
            try {
                ErrorResponseDTO error = badRequest.getResponseBodyAs(ErrorResponseDTO.class);
                if (error != null && error.message() != null && !error.message().isBlank()) {
                    return error.message();
                }
            } catch (RuntimeException e) {
                log.debug("No se pudo leer el cuerpo de error del backend", e);
            }
        }
        return "No pudimos guardar tus datos. Intentá nuevamente en unos minutos.";
    }

    // Id de la persona o entidad del usuario en donaciones-service. Si no se puede obtener queda null
    // y el login sigue: las vistas que lo necesitan lo informan
    private Long buscarIdPerfil(AuthResponseDTO respuesta) {
        if (respuesta.getRol() == null) {
            return null;
        }
        Long usuarioId = respuesta.getUsuarioId();
        String token = respuesta.getAccessToken();
        try {
            return switch (respuesta.getRol()) {
                case DONANTE_HUMANO -> primerId(personasApiClient.obtenerPersonasHumanasDelUsuario(usuarioId, token), PersonaHumanaDTO::id);
                case DONANTE_JURIDICO -> primerId(personasApiClient.obtenerPersonasJuridicasDelUsuario(usuarioId, token), PersonaJuridicaDTO::id);
                case ENTIDAD_BENEFICIARIA -> primerId(personasApiClient.obtenerEntidadesDelUsuario(usuarioId, token), EntidadBeneficiariaDTO::id);
                case ADMIN, DONANTE, CHOFER -> null;
            };
        } catch (WebClientException ex) {
            log.warn("No se pudo obtener la persona o entidad de {}: {}", respuesta.getNombreDeUsuario(), ex.getMessage());
            return null;
        }
    }

    private <T> Long primerId(List<T> resultados, Function<T, Long> id) {
        return resultados == null || resultados.isEmpty() ? null : id.apply(resultados.get(0));
    }

    private void establecerSesionSpringSecurity(AuthResponseDTO respuesta, Long idPerfil, HttpServletRequest request) {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        if (respuesta.getRol() != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + respuesta.getRol().name()));
            if (respuesta.getRol() == RolDTO.DONANTE_HUMANO || respuesta.getRol() == RolDTO.DONANTE_JURIDICO) {
                authorities.add(new SimpleGrantedAuthority("ROLE_DONANTE"));
            }
        } else {
            authorities.add(new SimpleGrantedAuthority("ROLE_DONANTE"));
        }

        // Los permisos viajan en el access token: cada uno queda como authority para usarlo en @PreAuthorize
        List<?> claimPermisos = jwtClaimsReader.leerClaims(respuesta.getAccessToken())
                .get(JwtClaimsReader.CLAIM_PERMISOS, List.class);
        List<String> permisos = claimPermisos == null ? List.of() : claimPermisos.stream().map(String::valueOf).toList();
        permisos.forEach(permiso -> authorities.add(new SimpleGrantedAuthority(permiso)));

        UsuarioAutenticado principal = UsuarioAutenticado.builder()
                .usuarioId(respuesta.getUsuarioId())
                .username(respuesta.getNombreDeUsuario())
                .accessToken(respuesta.getAccessToken())
                .refreshToken(respuesta.getRefreshToken())
                .rol(respuesta.getRol())
                .permisos(permisos)
                .donanteId(respuesta.getRol() == RolDTO.ENTIDAD_BENEFICIARIA ? null : idPerfil)
                .entidadId(respuesta.getRol() == RolDTO.ENTIDAD_BENEFICIARIA ? idPerfil : null)
                .build();

        UsuarioAuthenticationToken authToken = new UsuarioAuthenticationToken(
                principal,
                respuesta.getAccessToken(),
                authorities
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authToken);
        SecurityContextHolder.setContext(context);

        HttpSession session = request.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        session.setAttribute("usuarioAutenticado", principal);
    }

    private void validarPasswords(String p1, String p2) {
        if (p1 == null || p1.isBlank()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
        if (p2 == null || !p1.equals(p2)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }
    }

    private void validarEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("El formato del email es inválido");
        }
    }

    private String normalizarGenero(String genero) {
        if (genero == null) {
            throw new IllegalArgumentException("El género es obligatorio");
        }
        return switch (genero.trim().toUpperCase()) {
            case "FEMENINO" -> "FEMENINO";
            case "MASCULINO" -> "MASCULINO";
            case "X", "OTRO" -> "X";
            default -> throw new IllegalArgumentException("El género seleccionado no es válido");
        };
    }

    private String normalizarTipoOrg(String tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de organización es obligatorio");
        }
        return switch (tipo.trim().toUpperCase()) {
            case "EMPRESA" -> "EMPRESA";
            case "GUBERNAMENTAL" -> "GUBERNAMENTAL";
            case "INSTITUCION", "INSTITUCIÓN" -> "INSTITUCION";
            case "ONG" -> "ONG";
            default -> throw new IllegalArgumentException("El tipo de organización seleccionado no es válido");
        };
    }

    private String normalizarRubro(String rubro) {
        if (rubro == null) {
            throw new IllegalArgumentException("El rubro es obligatorio");
        }
        return switch (rubro.trim().toUpperCase()) {
            case "AGRICULTURA" -> "AGRICULTURA";
            case "GANADERIA", "GANADERÍA" -> "GANADERIA";
            case "CAZA" -> "CAZA";
            case "PESCA" -> "PESCA";
            case "MANUFACTURERIA", "MANUFACTURA" -> "MANUFACTURERIA";
            case "SERVICIOS" -> "SERVICIOS";
            case "CONSTRUCCION", "CONSTRUCCIÓN" -> "CONSTRUCCION";
            case "TECNOLOGIA", "TECNOLOGÍA" -> "TECNOLOGIA";
            case "TRANSPORTE" -> "TRANSPORTE";
            case "TURISMO" -> "TURISMO";
            case "INFORMACION_Y_COMUNICACIONES", "INFORMACIÓN Y COMUNICACIONES" -> "INFORMACION_Y_COMUNICACIONES";
            case "INMOBILIARIO" -> "INMOBILIARIO";
            default -> throw new IllegalArgumentException("El rubro seleccionado no es válido");
        };
    }
}
