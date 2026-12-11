package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.CategoriasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.RecepcionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.PaginaDonacionesDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.RecepcionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.DetalleDonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.FotoRecepcionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DonacionesServiceRecepcionTest {

    private RecepcionesApiClient recepcionesApiClient;
    private DonacionesService service;

    @BeforeEach
    void setUp() {
        recepcionesApiClient = mock(RecepcionesApiClient.class);
        service = new DonacionesService(mock(DonacionesApiClient.class), mock(CategoriasApiClient.class), recepcionesApiClient);
    }

    @Test
    void elListadoPublicoIncluyeLasFotosDeRecepcion() {
        when(recepcionesApiClient.obtener(List.of(4L))).thenReturn(List.of(
                new RecepcionDTO(4L, LocalDateTime.of(2026, 12, 11, 10, 0), List.of("cajas.jpg", "remito.png"))));

        List<DetalleDonacionDTO> detalles = service.mapearDetalles(pagina(donacion(4L, EstadoDonacion.ENTREGADA)));

        assertEquals("11/12/2026", detalles.get(0).recepcion().fecha());
        assertEquals(List.of(
                new FotoRecepcionDTO("/recepciones/4/fotos/0?v=20261211100000", "cajas.jpg"),
                new FotoRecepcionDTO("/recepciones/4/fotos/1?v=20261211100000", "remito.png")), detalles.get(0).recepcion().fotos());
    }

    @Test
    void unaRecepcionRehechaCambiaLaUrlDeSusFotos() {
        when(recepcionesApiClient.obtener(List.of(4L))).thenReturn(
                List.of(new RecepcionDTO(4L, LocalDateTime.of(2026, 12, 11, 10, 0), List.of("consola.png"))),
                List.of(new RecepcionDTO(4L, LocalDateTime.of(2026, 12, 11, 10, 5, 47), List.of("arroz.png"))));

        String antes = service.mapearDetalles(pagina(donacion(4L, EstadoDonacion.ENTREGADA))).get(0).recepcion().fotos().get(0).url();
        String despues = service.mapearDetalles(pagina(donacion(4L, EstadoDonacion.ENTREGADA))).get(0).recepcion().fotos().get(0).url();

        assertEquals("/recepciones/4/fotos/0?v=20261211100000", antes);
        assertEquals("/recepciones/4/fotos/0?v=20261211100547", despues);
    }

    @Test
    void soloSeConsultanLasDonacionesEntregadas() {
        List<DetalleDonacionDTO> detalles = service.mapearDetalles(pagina(donacion(5L, EstadoDonacion.EN_TRASLADO)));

        assertNull(detalles.get(0).recepcion());
        verifyNoInteractions(recepcionesApiClient);
    }

    @Test
    void siLogisticaNoRespondeSeMuestranLasDonacionesSinFotos() {
        when(recepcionesApiClient.obtener(anyList())).thenThrow(
                new WebClientRequestException(new RuntimeException("caído"), org.springframework.http.HttpMethod.GET,
                        URI.create("http://logistica"), org.springframework.http.HttpHeaders.EMPTY));

        List<DetalleDonacionDTO> detalles = service.mapearDetalles(pagina(donacion(4L, EstadoDonacion.ENTREGADA)));

        assertEquals(1, detalles.size());
        assertNull(detalles.get(0).recepcion());
    }

    private PaginaDonacionesDTO pagina(DonacionDTO... donaciones) {
        return new PaginaDonacionesDTO(List.of(donaciones), 0, 10, (long) donaciones.length, 1, true, true);
    }

    private DonacionDTO donacion(Long id, EstadoDonacion estado) {
        DonacionDTO donacion = mock(DonacionDTO.class);
        when(donacion.id()).thenReturn(id);
        when(donacion.estado()).thenReturn(estado);
        return donacion;
    }
}
