package ar.edu.utn.frba.ddsi.donatrack_frontend;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.RutasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.autenticacion.AutenticacionApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.PersonasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.RutaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;

@SpringBootTest
class ChoferFlujo5Test {
    @Autowired WebApplicationContext context;
    @MockitoBean RutasApiClient rutas;
    @MockitoBean AutenticacionApiClient autenticacion;
    @MockitoBean PersonasApiClient personas;
    @MockitoBean JwtClaimsReader claimsReader;
    MockMvc mvc;
    @BeforeEach void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        when(rutas.listar()).thenReturn(List.of());
    }
    private UsuarioAuthenticationToken chofer(boolean permiso) {
        var usuario = UsuarioAutenticado.builder().username("chofer-real").usuarioId(10L).rol(RolDTO.CHOFER).accessToken("jwt-chofer").build();
        var permisos = new ArrayList<SimpleGrantedAuthority>(); permisos.add(new SimpleGrantedAuthority("ROLE_CHOFER"));
        if (permiso) permisos.add(new SimpleGrantedAuthority("INICIAR_RUTA"));
        return new UsuarioAuthenticationToken(usuario, "", permisos);
    }
    private RutaDTO ruta(String estado) {
        return new RutaDTO("r1", "ABC123", "c1", "COD1", "chofer-real", estado, "2026-12-05T09:00:00", null,
                !"PLANIFICADA".equals(estado), List.of(
                new RutaDTO.ParadaDTO(1, "e2", 2L, 3L, "Comedor", "Primera calle", null, null, "ASIGNADA"),
                new RutaDTO.ParadaDTO(2, "e1", 1L, 3L, "Comedor", "Segunda calle", null, null, "ASIGNADA")));
    }
    @Test void loginChoferNoBuscaPerfilDonanteYRedirigeASuPanel() throws Exception {
        when(autenticacion.login(any())).thenReturn(AuthResponseDTO.builder().rol(RolDTO.CHOFER).usuarioId(10L)
                .nombreDeUsuario("chofer-real").accessToken("jwt").refreshToken("refresh").build());
        var claims = io.jsonwebtoken.Jwts.claims(Map.of("permisos", List.of("INICIAR_RUTA")));
        when(claimsReader.leerClaims("jwt")).thenReturn(claims);
        var result = mvc.perform(post("/auth/login").param("username", "chofer-real").param("password", "clave"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/chofer/recorridos")).andReturn();
        var principal = (UsuarioAutenticado) result.getRequest().getSession().getAttribute("usuarioAutenticado");
        assertEquals(RolDTO.CHOFER, principal.getRol()); assertNull(principal.getDonanteId()); assertNull(principal.getEntidadId());
        verifyNoInteractions(personas);
        mvc.perform(get("/panel").with(authentication(chofer(true)))).andExpect(redirectedUrl("/chofer/recorridos"));
        mvc.perform(get("/auth/registrar")).andExpect(content().string(not(containsString("CHOFER"))));
    }
    @Test void detalleConservaOrdenEInicioUsaSesionIgnorandoUsuarioEditableYReenvios() throws Exception {
        when(rutas.listar()).thenReturn(List.of(ruta("PLANIFICADA"))); when(rutas.obtener("r1")).thenReturn(ruta("PLANIFICADA"));
        var session = new MockHttpSession();
        var result = mvc.perform(get("/chofer/recorridos").param("rutaId", "r1").session(session).with(authentication(chofer(true))))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Iniciar recorrido"))).andReturn();
        String html = result.getResponse().getContentAsString();
        assertTrue(html.indexOf("Primera calle") < html.indexOf("Segunda calle"));
        assertFalse(html.contains("name=\"usuarioResponsable\""));
        var tokens = (Map<?, ?>) result.getModelAndView().getModel().get("tokensInicio");
        String token = tokens.get("r1").toString();
        mvc.perform(post("/chofer/recorridos/r1/iniciar").session(session).with(authentication(chofer(true)))
                .param("token", token).param("usuarioResponsable", "otro-usuario"))
                .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("exitoInicio"));
        mvc.perform(post("/chofer/recorridos/r1/iniciar").session(session).with(authentication(chofer(true))).param("token", token))
                .andExpect(flash().attributeExists("errorInicio"));
        verify(rutas, times(1)).iniciar("r1", "chofer-real");
        when(rutas.listar()).thenReturn(List.of(ruta("EN_CURSO"))); when(rutas.obtener("r1")).thenReturn(ruta("EN_CURSO"));
        mvc.perform(get("/chofer/recorridos").param("rutaId", "r1").session(session).with(authentication(chofer(true))))
                .andExpect(content().string(not(containsString(">Iniciar recorrido</button>")))).andExpect(content().string(containsString("EN_CURSO")));
    }
    @Test void accesoRestringidoYEstadosVaciosOErrorDiferenciados() throws Exception {
        mvc.perform(get("/chofer/recorridos")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/chofer/recorridos").with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
        mvc.perform(get("/admin/logistica").with(authentication(chofer(true)))).andExpect(status().isForbidden());
        mvc.perform(post("/chofer/recorridos/r1/iniciar").param("token", "x").with(authentication(chofer(false))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/chofer/recorridos").with(authentication(chofer(true))))
                .andExpect(content().string(containsString("No hay recorridos para mostrar")));
        when(rutas.listar()).thenThrow(WebClientResponseException.create(503, "Caído", null, null, null));
        when(rutas.obtener("ajena")).thenThrow(WebClientResponseException.create(403, "Prohibido", null, null, null));
        mvc.perform(get("/chofer/recorridos").param("rutaId", "ajena").with(authentication(chofer(true))))
                .andExpect(status().isOk()).andExpect(model().attributeExists("errorRecorridos", "errorDetalle"))
                .andExpect(content().string(not(containsString("No hay recorridos para mostrar"))));
        verify(rutas, never()).iniciar(any(), any());
    }
    @Test void conflictoDeInicioSeInformaSinCambiarElEstado() throws Exception {
        when(rutas.listar()).thenReturn(List.of(ruta("PLANIFICADA")));
        var session = new MockHttpSession();
        var result = mvc.perform(get("/chofer/recorridos").session(session).with(authentication(chofer(true)))).andReturn();
        var tokens = (Map<?, ?>) result.getModelAndView().getModel().get("tokensInicio");
        when(rutas.iniciar("r1", "chofer-real")).thenThrow(WebClientResponseException.create(409, "Conflicto", null,
                "La ruta ya fue iniciada".getBytes(java.nio.charset.StandardCharsets.UTF_8), java.nio.charset.StandardCharsets.UTF_8));
        mvc.perform(post("/chofer/recorridos/r1/iniciar").session(session).with(authentication(chofer(true)))
                .param("token", tokens.get("r1").toString())).andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("errorInicio", "La ruta ya fue iniciada"));
    }
}
