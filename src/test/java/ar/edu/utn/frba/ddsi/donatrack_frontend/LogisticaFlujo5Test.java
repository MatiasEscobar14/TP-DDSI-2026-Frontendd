package ar.edu.utn.frba.ddsi.donatrack_frontend;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.EstadisticasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.autenticacion.AutenticacionApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.config.WebClientConfig;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.reactive.function.client.*;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import reactor.core.publisher.Mono;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
@SpringBootTest
class LogisticaFlujo5Test {
    @Autowired WebApplicationContext context;
    @MockitoBean CamionesApiClient camiones;
    @MockitoBean EntregasApiClient entregas;
    @MockitoBean EstadisticasApiClient estadisticas;
    @MockitoBean PlanificacionApiClient planificacion;
    @MockitoBean RutasApiClient rutas;
    @MockitoBean DonacionesLogisticaApiClient donacionesLogistica;
    MockMvc mvc;

    @BeforeEach void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        when(camiones.obtenerCamiones()).thenReturn(List.of());
        when(rutas.listar()).thenReturn(List.of());
        when(donacionesLogistica.pendientes()).thenReturn(List.of());
        when(entregas.obtenerEntregas(anyInt(), anyInt())).thenReturn(paginaEntregas());
        when(estadisticas.obtenerEstadisticas()).thenReturn(new EstadisticasDTO(27, 10, 5, 8, 3));
        when(estadisticas.obtenerActividadMensual(6)).thenReturn(List.of(new ActividadMensualDTO(2026, 11, 7, 2)));
    }

    @Test void conservaPaginacionVolverPendienteYDisponibilidadReal() throws Exception {
        var camion = new CamionDTO(); camion.setIdCamion("c1"); camion.setPatente("AB123CD");
        camion.setEstaEnDeposito(true); camion.setDisponibleParaPlanificacion(false);
        when(camiones.obtenerCamiones()).thenReturn(List.of(camion));
        var entrega = new EntregaDTO(); entrega.setId("e1"); entrega.setEstado("NO_RECIBIDA");
        var pagina = paginaEntregas(entrega); pagina.setNumber(1); pagina.setTotalPages(3); pagina.setSize(10);
        when(entregas.obtenerEntregas(1, 10)).thenReturn(pagina);
        mvc.perform(get("/admin/logistica").param("page", "1").param("size", "10").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(model().attribute("camionesDisponibles", 0L))
                .andExpect(model().attributeExists("camionFormulario", "envioPlanificacion", "paginaEntregas"))
                .andExpect(content().string(containsString("Página 2 de 3")))
                .andExpect(content().string(containsString("/entregas/e1/volver-pendiente")))
                .andExpect(content().string(containsString("/camiones/c1/conductor")))
                .andExpect(content().string(containsString("/camiones/c1/regreso-deposito")))
                .andExpect(content().string(containsString("data-editar-camion=\"c1\"")));
        verify(entregas).obtenerEntregas(1, 10);
        when(entregas.obtenerEntregas(1, 10)).thenThrow(WebClientResponseException.create(503, "Caído", null, null, null));
        mvc.perform(get("/admin/logistica").param("page", "1").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(model().attributeExists("errorListadoEntregas"))
                .andExpect(content().string(not(containsString("No hay entregas registradas."))));
    }

    @Test void renderizaDatosRealesSinAsignacionesNiEstadosInventados() throws Exception {
        var camion = new CamionDTO(); camion.setIdCamion("id-real"); camion.setPatente("AB123CD");
        camion.setChofer("Ana"); camion.setEstaEnDeposito(false); camion.setDescripcionDonacion("Donación #42");
        when(camiones.obtenerCamiones()).thenReturn(List.of(camion));
        var activa = new EntregaDTO(); activa.setEstado("EN_TRASLADO");
        var finalizada = new EntregaDTO(); finalizada.setEstado("ENTREGADA");
        when(entregas.obtenerEntregas(anyInt(), anyInt())).thenReturn(paginaEntregas(activa, finalizada));
        mvc.perform(get("/admin/logistica").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
                .andExpect(model().attribute("totalCamiones", 1)).andExpect(model().attribute("entregasActivas", 1L))
                .andExpect(content().string(containsString("AB123CD"))).andExpect(content().string(containsString("Ana")))
                .andExpect(content().string(containsString("Fuera del depósito")))
                .andExpect(content().string(containsString("Noviembre 2026: 7 donaciones")))
                .andExpect(content().string(not(containsString("TRK-003"))))
                .andExpect(content().string(containsString("/admin/logistica/planificaciones")));
    }

    @Test void distingueFlotaVaciaDeServicioCaidoYConservaDatosParciales() throws Exception {
        mvc.perform(get("/admin/logistica").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
                .andExpect(content().string(containsString("No hay camiones registrados.")))
                .andExpect(model().attribute("totalCamiones", 0));
        when(camiones.obtenerCamiones()).thenThrow(WebClientResponseException.create(503, "Caído", null, null, null));
        mvc.perform(get("/admin/logistica").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
                .andExpect(model().attributeExists("errorCamiones", "estadisticas", "actividadMensual"))
                .andExpect(model().attributeDoesNotExist("totalCamiones"))
                .andExpect(content().string(not(containsString("No hay camiones registrados."))));
    }

    @Test void conservaManejoDePermisosDelBackend() throws Exception {
        when(camiones.obtenerCamiones()).thenThrow(WebClientResponseException.create(403, "Prohibido", null, null, null));
        mvc.perform(get("/admin/logistica").with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
    }

    @Test void clienteRespetaContratoBackendYEnvioDelJwtExistente() {
        AtomicReference<ClientRequest> enviado = new AtomicReference<>();
        var builder = WebClient.builder().exchangeFunction(req -> {
            enviado.set(req);
            return Mono.just(ClientResponse.create(HttpStatus.OK).header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body("[{\"idCamion\":\"uuid-1\",\"patente\":\"AB123CD\",\"chofer\":\"Ana\",\"estaEnDeposito\":true,\"capacidadCarga\":1500,\"capacidadVolumen\":12,\"altura\":3,\"latitud\":-34.6,\"longitud\":-58.4}]").build());
        });
        var usuario = UsuarioAutenticado.builder().usuarioId(1L).username("admin").rol(RolDTO.ADMIN).accessToken("token-de-prueba").build();
        SecurityContextHolder.getContext().setAuthentication(new UsuarioAuthenticationToken(usuario, "", List.of()));
        try {
            var web = new WebClientConfig().logisticaWebClient(
                    builder,
                    "http://logistica",
                    new ClientIpForwardingFilter(),
                    new AccessTokenFilter(mock(AutenticacionApiClient.class))
            );
            var resultado = new CamionesApiClient(web).obtenerCamiones().getFirst();
            assertEquals("uuid-1", resultado.getId()); assertEquals("Ana", resultado.getConductor());
            assertTrue(resultado.getEstaEnDeposito()); assertEquals(1500.0, resultado.getCapacidadCarga());
            assertEquals("/logistica-service/camiones", enviado.get().url().getPath());
            assertEquals("Bearer token-de-prueba", enviado.get().headers().getFirst(HttpHeaders.AUTHORIZATION));
        } finally { SecurityContextHolder.clearContext(); }
    }

    @Test void renderizaSeccionesMedidasYParadasEnElOrdenDelBackend() throws Exception {
        var c = new CamionDTO(); c.setIdCamion("c1"); c.setCodigo("COD1"); c.setPatente("ABC123");
        c.setConductor("chofer-real"); c.setCapacidadCarga(2500.0); c.setCapacidadVolumen(30.0); c.setAltura(3.5);
        c.setEstado("RESERVADO"); c.setDisponibleParaPlanificacion(false);
        when(camiones.obtenerCamiones()).thenReturn(List.of(c));
        when(donacionesLogistica.pendientes()).thenReturn(List.of(new DonacionPendienteDTO(20L, "Sillas reales", 2L, "Comedor real", "ASIGNACION_REALIZADA", null, null, true, false)));
        var r = new RutaDTO("ruta1", "ABC123", "c1", "COD1", "chofer-real", "PLANIFICADA", "2026-12-05T10:00:00", null, false,
                List.of(new RutaDTO.ParadaDTO(1, "entrega-b", 7L, 2L, "Comedor real", "Primera calle", "-34.6", "-58.4", "ASIGNADA"),
                        new RutaDTO.ParadaDTO(2, "entrega-a", 8L, 2L, "Comedor real", "Segunda calle", "-34.7", "-58.5", "ASIGNADA")));
        when(rutas.listar()).thenReturn(List.of(r)); when(rutas.obtener("ruta1")).thenReturn(r);
        var response = mvc.perform(get("/admin/logistica").param("rutaId", "ruta1").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(model().attribute("camionesDisponibles", 0L))
                .andExpect(content().string(containsString("chofer-real"))).andExpect(content().string(containsString("Medidas pendientes")))
                .andExpect(content().string(containsString("RESERVADO"))).andReturn().getResponse().getContentAsString();
        assertTrue(response.indexOf("Primera calle") < response.indexOf("Segunda calle"));
        assertTrue(response.contains("2500.0"));
    }

    @Test void seleccionVaciaNuncaSeConvierteEnGeneralYElReenvioNoDuplica() throws Exception {
        var session = new org.springframework.mock.web.MockHttpSession();
        var pagina = mvc.perform(get("/admin/logistica").session(session).with(user("admin").roles("ADMIN"))).andReturn();
        var envio = (ar.edu.utn.frba.ddsi.donatrack_frontend.services.LogisticaAdministracionService.Envio) pagina.getModelAndView().getModel().get("envioPlanificacion");
        String token = envio.getToken();
        mvc.perform(post("/admin/logistica/planificaciones").session(session).with(user("admin").roles("ADMIN"))
                        .param("token", token).param("modo", "SELECCION"))
                .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("errorOperacion"));
        verifyNoInteractions(planificacion);
        when(planificacion.ejecutar(null)).thenReturn(new EjecucionPlanificacionDTO.Ejecucion("e1", "PENDIENTE", null, null, List.of(), List.of()));
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/admin/logistica/planificaciones").session(session).with(user("admin").roles("ADMIN"))
                            .param("token", token).param("modo", "GENERAL"))
                    .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/logistica?ejecucionId=e1#planificacion"));
        }
        verify(planificacion, times(1)).ejecutar(null);
        var detalle = new EjecucionPlanificacionDTO(new EjecucionPlanificacionDTO.Ejecucion("e1", "SOLICITADA", null, null, List.of(), List.of()),
                "COMPLETADA", true, false, List.of(new EjecucionPlanificacionDTO.Solicitud("p1", "e1", "COMPLETADA", true, null,
                List.of("r1"), List.of(new EjecucionPlanificacionDTO.DonacionResultado("d1", 1L)), List.of())), List.of());
        when(planificacion.consultar("e1")).thenReturn(detalle);
        mvc.perform(get("/admin/logistica/ejecuciones/e1").session(session).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("data-finalizada=\"true\"")))
                .andExpect(content().string(containsString("rutaId=r1")));
        assertFalse(envio.isBloqueado()); assertNotEquals(token, envio.getToken());
    }

    @Test void conflictosSeMuestranYLosFormulariosUsanLosDtosDelBackend() throws Exception {
        when(camiones.modificar(eq("c1"), any())).thenThrow(WebClientResponseException.create(409, "Conflicto", null,
                "El camión tiene trabajo asignado".getBytes(java.nio.charset.StandardCharsets.UTF_8), java.nio.charset.StandardCharsets.UTF_8));
        mvc.perform(post("/admin/logistica/camiones/guardar").with(user("admin").roles("ADMIN")).param("id", "c1")
                        .param("codigo", "COD1").param("patente", "ABC123").param("capacidadCarga", "500").param("capacidadVolumen", "10").param("altura", "3"))
                .andExpect(status().is3xxRedirection()).andExpect(flash().attribute("errorOperacion", "El camión tiene trabajo asignado"))
                .andExpect(flash().attributeExists("camionFormulario"));
        verify(camiones).modificar("c1", new CamionFormulario("COD1", "ABC123", 10.0, 3.0, 500.0));
        mvc.perform(post("/admin/logistica/donaciones/20/medidas").with(user("admin").roles("ADMIN"))
                .param("pesoTotalKg", "20.5").param("volumenTotalM3", "1.2")).andExpect(status().is3xxRedirection());
        verify(donacionesLogistica).medir(20L, new DonacionesLogisticaApiClient.Medidas(20.5, 1.2));
        mvc.perform(post("/admin/logistica/camiones/c1/eliminar").with(user("donante").roles("DONANTE"))).andExpect(status().isForbidden());
        verify(camiones, never()).eliminar(any());
    }

    @Test void envioInciertoBloqueaOtroIntentoSinInventarUnResultado() throws Exception {
        var session = new org.springframework.mock.web.MockHttpSession();
        var pagina = mvc.perform(get("/admin/logistica").session(session).with(user("admin").roles("ADMIN"))).andReturn();
        var envio = (ar.edu.utn.frba.ddsi.donatrack_frontend.services.LogisticaAdministracionService.Envio) pagina.getModelAndView().getModel().get("envioPlanificacion");
        when(planificacion.ejecutar(any())).thenThrow(new IllegalStateException("Timeout", new java.util.concurrent.TimeoutException()));
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/admin/logistica/planificaciones").session(session).with(user("admin").roles("ADMIN"))
                            .param("token", envio.getToken()).param("modo", "SELECCION").param("donacionIds", "20").param("camionIds", "c1"))
                    .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("errorOperacion"));
        }
        verify(planificacion, times(1)).ejecutar(new PlanificacionApiClient.Alcance(List.of(20L), List.of("c1")));
        assertTrue(envio.isBloqueado()); assertTrue(envio.isIncierto());
        when(planificacion.consultar("recuperada")).thenReturn(new EjecucionPlanificacionDTO(
                new EjecucionPlanificacionDTO.Ejecucion("recuperada", "SOLICITADA", null, null, List.of(20L), List.of("c1")),
                "COMPLETADA", true, true, List.of(), List.of()));
        mvc.perform(post("/admin/logistica/planificaciones/recuperar").session(session).with(user("admin").roles("ADMIN"))
                        .param("ejecucionId", "recuperada").param("confirmada", "true"))
                .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("exitoOperacion"));
        assertFalse(envio.isBloqueado()); assertFalse(envio.isIncierto());
        verify(planificacion, times(1)).ejecutar(any());
    }

    @Test void consultaManualMantienePendienteYBotonSoloParaSolicitudesNoFinalizadas() throws Exception {
        var detalle = new EjecucionPlanificacionDTO(new EjecucionPlanificacionDTO.Ejecucion("e1", "SOLICITADA", null, null, List.of(), List.of()),
                "EN_PROCESO", false, false, List.of(
                new EjecucionPlanificacionDTO.Solicitud("p-pendiente", "e1", "ENVIADA", false, null, List.of(), List.of(), List.of()),
                new EjecucionPlanificacionDTO.Solicitud("p-finalizada", "e1", "COMPLETADA", true, null, List.of(), List.of(), List.of())), List.of());
        when(planificacion.consultar("e1")).thenReturn(detalle);
        mvc.perform(post("/admin/logistica/planificaciones/p-pendiente/consultar-resultado").param("ejecucionId", "e1")
                        .with(user("admin").roles("ADMIN"))).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/logistica?ejecucionId=e1#planificacion")).andExpect(flash().attributeExists("exitoOperacion"));
        verify(planificacion).consultarResultadoOptimizador("p-pendiente");
        mvc.perform(get("/admin/logistica/ejecuciones/e1").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("p-pendiente/consultar-resultado")))
                .andExpect(content().string(not(containsString("p-finalizada/consultar-resultado"))))
                .andExpect(content().string(containsString("EN_PROCESO")));
    }

    @Test void consultaManualInformaErrorYRespetaAccesoAdministrativo() throws Exception {
        doThrow(WebClientResponseException.create(503, "Proveedor no disponible", null, null, null))
                .when(planificacion).consultarResultadoOptimizador("p1");
        mvc.perform(post("/admin/logistica/planificaciones/p1/consultar-resultado").param("ejecucionId", "e1")
                        .with(user("admin").roles("ADMIN"))).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/logistica?ejecucionId=e1#planificacion")).andExpect(flash().attributeExists("errorOperacion"));
        mvc.perform(post("/admin/logistica/planificaciones/p1/consultar-resultado").param("ejecucionId", "e1")
                .with(user("chofer").roles("CHOFER"))).andExpect(status().isForbidden());
        verify(planificacion, times(1)).consultarResultadoOptimizador("p1");
    }

    @Test void clienteConsultaAlOptimizadorUsandoPostAlBackend() {
        var enviado = new AtomicReference<ClientRequest>();
        var web = WebClient.builder().baseUrl("http://logistica/logistica-service").exchangeFunction(req -> {
            enviado.set(req);
            return Mono.just(ClientResponse.create(HttpStatus.OK).header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body("{\"requestId\":\"p1\",\"status\":\"PENDING\"}").build());
        }).build();
        new PlanificacionApiClient(web).consultarResultadoOptimizador("p1");
        assertEquals(HttpMethod.POST, enviado.get().method());
        assertEquals("/logistica-service/planificaciones/p1/consultar-resultado", enviado.get().url().getPath());
    }

    private PaginaEntregasDTO paginaEntregas(EntregaDTO... items) {
        PaginaEntregasDTO pagina = new PaginaEntregasDTO();
        pagina.setContent(List.of(items)); // Ajustá al setter real si se llama distinto
        return pagina;
    }
}