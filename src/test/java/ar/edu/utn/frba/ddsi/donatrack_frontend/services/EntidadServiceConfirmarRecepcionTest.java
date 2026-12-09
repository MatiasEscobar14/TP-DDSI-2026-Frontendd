package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.EntidadesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.NecesidadesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.EntregasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.PaginaEntregasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.exceptions.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
class EntidadServiceConfirmarRecepcionTest {

    private static final Long ENTIDAD = 6L;
    private static final Long DONACION = 24L;

    private DonacionesApiClient donacionesApiClient;
    private EntregasApiClient entregasApiClient;
    private EntidadService service;

    private final MultipartFile foto = new MockMultipartFile("fotos", "recepcion.jpg", "image/jpeg", new byte[]{1, 2, 3});

    @BeforeEach
    void setUp() {
        donacionesApiClient = mock(DonacionesApiClient.class);
        entregasApiClient = mock(EntregasApiClient.class);
        service = new EntidadService(mock(EntidadesApiClient.class), donacionesApiClient,
                mock(NecesidadesApiClient.class), entregasApiClient);
    }

    @Test
    void confirmaLaEntregaEnTrasladoDeLaDonacion() {
        donacionEnTrasladoDeLaEntidad();
        when(entregasApiClient.obtenerEntregas(anyInt(), anyInt())).thenReturn(paginaEntregas(
                entrega("e-vieja", DONACION, "NO_RECIBIDA"),
                entrega("e-otra", 99L, "EN_TRASLADO"),
                entrega("e-1", DONACION, "EN_TRASLADO")));

        service.confirmarRecepcion(ENTIDAD, DONACION, List.of(foto), "comedor@mail.com");

        verify(entregasApiClient).confirmarRecepcion(eq("e-1"), eq(List.of(foto)), eq("comedor@mail.com"));
        verify(donacionesApiClient).obtenerDeEntidad(eq(ENTIDAD),
                argThat((DonacionFiltroDTO filtro) -> filtro.estado() == EstadoDonacion.EN_TRASLADO));
    }

    @Test
    void ignoraLosArchivosVacios() {
        donacionEnTrasladoDeLaEntidad();
        when(entregasApiClient.obtenerEntregas(anyInt(), anyInt())).thenReturn(
                paginaEntregas(entrega("e-1", DONACION, "EN_TRASLADO")));
        MultipartFile vacia = new MockMultipartFile("fotos", "", "application/octet-stream", new byte[0]);

        service.confirmarRecepcion(ENTIDAD, DONACION, List.of(vacia, foto), "comedor@mail.com");

        verify(entregasApiClient).confirmarRecepcion(eq("e-1"), eq(List.of(foto)), anyString());
    }

    @Test
    void rechazaSinFotos() {
        MultipartFile vacia = new MockMultipartFile("fotos", "", "application/octet-stream", new byte[0]);

        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.confirmarRecepcion(ENTIDAD, DONACION, List.of(vacia), "comedor@mail.com"));

        assertEquals("Subí al menos una foto de los bienes recibidos.", ex.getMessage());
        verifyNoInteractions(donacionesApiClient, entregasApiClient);
    }

    @Test
    void rechazaArchivosQueNoSonImagenes() {
        MultipartFile pdf = new MockMultipartFile("fotos", "remito.pdf", "application/pdf", new byte[]{1});

        assertThrows(ValidationException.class,
                () -> service.confirmarRecepcion(ENTIDAD, DONACION, List.of(pdf), "comedor@mail.com"));

        verifyNoInteractions(donacionesApiClient, entregasApiClient);
    }

    @Test
    void rechazaFotosQueEntreTodasSuperanLos10MB() {
        byte[] seisMB = new byte[6 * 1024 * 1024];
        MultipartFile primera = new MockMultipartFile("fotos", "a.jpg", "image/jpeg", seisMB);
        MultipartFile segunda = new MockMultipartFile("fotos", "b.jpg", "image/jpeg", seisMB);

        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.confirmarRecepcion(ENTIDAD, DONACION, List.of(primera, segunda), "comedor@mail.com"));

        assertEquals("Entre todas las fotos pueden pesar hasta 10 MB.", ex.getMessage());
        verifyNoInteractions(donacionesApiClient, entregasApiClient);
    }

    @Test
    void rechazaUnaDonacionQueNoEstaEnTrasladoParaLaEntidad() {
        when(donacionesApiClient.obtenerDeEntidad(eq(ENTIDAD), any())).thenReturn(List.of());

        assertThrows(ValidationException.class,
                () -> service.confirmarRecepcion(ENTIDAD, DONACION, List.of(foto), "comedor@mail.com"));

        verify(entregasApiClient, never()).confirmarRecepcion(anyString(), anyList(), anyString());
    }

    @Test
    void rechazaSiLaDonacionNoTieneEntregaEnTraslado() {
        donacionEnTrasladoDeLaEntidad();
        when(entregasApiClient.obtenerEntregas(anyInt(), anyInt())).thenReturn(
                paginaEntregas(entrega("e-1", DONACION, "ASIGNADA")));

        assertThrows(ValidationException.class,
                () -> service.confirmarRecepcion(ENTIDAD, DONACION, List.of(foto), "comedor@mail.com"));

        verify(entregasApiClient, never()).confirmarRecepcion(anyString(), anyList(), anyString());
    }

    private PaginaEntregasDTO paginaEntregas(EntregaDTO... items) {
        PaginaEntregasDTO pagina = new PaginaEntregasDTO();
        pagina.setContent(List.of(items)); // Ajustá al setter real si se llama distinto
        return pagina;
    }

    private void donacionEnTrasladoDeLaEntidad() {
        DonacionDTO donacion = mock(DonacionDTO.class);
        when(donacion.id()).thenReturn(DONACION);
        when(donacionesApiClient.obtenerDeEntidad(eq(ENTIDAD), any())).thenReturn(List.of(donacion));
    }

    private EntregaDTO entrega(String id, Long idDonacion, String estado) {
        EntregaDTO entrega = new EntregaDTO();
        entrega.setIdEntrega(id);
        entrega.setIdDonacion(idDonacion);
        entrega.setEstado(estado);
        return entrega;
    }
}