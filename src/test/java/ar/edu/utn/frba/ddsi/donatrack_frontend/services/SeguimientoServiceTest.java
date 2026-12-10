package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.CamionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.EntregasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.PaginaEntregasDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SeguimientoServiceTest {

    private DonacionesApiClient donacionesApiClient;
    private EntregasApiClient entregasApiClient;
    private CamionesApiClient camionesApiClient;
    private SeguimientoService service;

    @BeforeEach
    void setUp() {
        donacionesApiClient = mock(DonacionesApiClient.class);
        entregasApiClient = mock(EntregasApiClient.class);
        camionesApiClient = mock(CamionesApiClient.class);
        LogisticaService logisticaService = new LogisticaService(camionesApiClient, entregasApiClient);
        service = new SeguimientoService(donacionesApiClient, logisticaService);
    }

    @Test
    void devuelveSoloLasEntregasEnTrasladoDeLasDonacionesPropias() {
        when(donacionesApiClient.obtenerDePersonaHumana(eq(3L), any()))
                .thenReturn(List.of(donacion(10L, EstadoDonacion.EN_TRASLADO)));
        when(entregasApiClient.obtenerEntregas(anyInt(), anyInt())).thenReturn(pagina(
                entrega(10L, "ENTREGADA", "VIEJA1"),
                entrega(10L, "EN_TRASLADO", "AA123BB"),
                entrega(99L, "EN_TRASLADO", "AJENA1")));

        List<EntregaDTO> enCamino = service.enCaminoDelDonante(RolDTO.DONANTE_HUMANO, 3L);

        assertEquals(1, enCamino.size());
        assertEquals("AA123BB", enCamino.get(0).getPatenteCamion());
    }

    @Test
    void usaLaPatenteDelCamionResponsableSiNoVieneSuelta() {
        when(donacionesApiClient.obtenerDeEntidad(eq(6L), any()))
                .thenReturn(List.of(donacion(10L, EstadoDonacion.EN_TRASLADO)));
        EntregaDTO entrega = entrega(10L, "EN_TRASLADO", null);
        CamionDTO camion = new CamionDTO();
        camion.setPatente("AC456DD");
        entrega.setCamionResponsable(camion);
        when(entregasApiClient.obtenerEntregas(anyInt(), anyInt())).thenReturn(pagina(entrega));

        assertEquals("AC456DD", service.enCaminoDeEntidad(6L).get(0).getPatenteCamion());
    }

    @Test
    void resuelveLaPatentePorIdCamionCuandoLogisticaNoLaInforma() {
        when(donacionesApiClient.obtenerDeEntidad(eq(6L), any()))
                .thenReturn(List.of(donacion(10L, EstadoDonacion.EN_TRASLADO)));
        EntregaDTO entrega = entrega(10L, "EN_TRASLADO", null);
        entrega.setIdCamion("cam-1");
        when(entregasApiClient.obtenerEntregas(anyInt(), anyInt())).thenReturn(pagina(entrega));
        CamionDTO camion = new CamionDTO();
        camion.setId("cam-1");
        camion.setPatente("AE789FF");
        when(camionesApiClient.obtenerCamiones()).thenReturn(List.of(camion));

        assertEquals("AE789FF", service.enCaminoDeEntidad(6L).get(0).getPatenteCamion());
    }

    @Test
    void sinDonacionesEnTrasladoNoConsultaLogistica() {
        when(donacionesApiClient.obtenerDePersonaJuridica(eq(3L), any()))
                .thenReturn(List.of(donacion(10L, EstadoDonacion.ENTREGADA)));

        assertTrue(service.enCaminoDelDonante(RolDTO.DONANTE_JURIDICO, 3L).isEmpty());
        verifyNoInteractions(entregasApiClient);
    }

    @Test
    void conLogisticaCaidaDevuelveListaVacia() {
        when(donacionesApiClient.obtenerDeEntidad(eq(6L), any()))
                .thenReturn(List.of(donacion(10L, EstadoDonacion.EN_TRASLADO)));
        when(entregasApiClient.obtenerEntregas(anyInt(), anyInt())).thenThrow(
                new WebClientRequestException(new RuntimeException("caído"), org.springframework.http.HttpMethod.GET,
                        URI.create("http://logistica/entregas"), new org.springframework.http.HttpHeaders()));

        assertTrue(service.enCaminoDeEntidad(6L).isEmpty());
    }

    private DonacionDTO donacion(Long id, EstadoDonacion estado) {
        return new DonacionDTO(id, null, "Frazadas", List.of(), null, estado, null, null, List.of(), null);
    }

    private EntregaDTO entrega(Long idDonacion, String estado, String patente) {
        EntregaDTO entrega = new EntregaDTO();
        entrega.setIdDonacion(idDonacion);
        entrega.setEstado(estado);
        entrega.setCamionPatente(patente);
        return entrega;
    }

    private PaginaEntregasDTO pagina(EntregaDTO... entregas) {
        PaginaEntregasDTO pagina = new PaginaEntregasDTO();
        pagina.setContent(List.of(entregas));
        pagina.setLast(true);
        return pagina;
    }
}
