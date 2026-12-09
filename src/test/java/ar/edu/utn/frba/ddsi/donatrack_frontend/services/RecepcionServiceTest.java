package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.EntregasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.PaginaEntregasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
class RecepcionServiceTest {

    private static final Long DONACION = 24L;

    private DonacionesApiClient donacionesApiClient;
    private EntregasApiClient entregasApiClient;
    private RecepcionService service;

    private final ResponseEntity<byte[]> archivo = ResponseEntity.ok(new byte[]{1});

    @BeforeEach
    void setUp() {
        donacionesApiClient = mock(DonacionesApiClient.class);
        entregasApiClient = mock(EntregasApiClient.class);
        service = new RecepcionService(donacionesApiClient, entregasApiClient);
    }

    @Test
    void elAdminVeLaFotoDeCualquierDonacion() {
        entregaConfirmada();

        assertEquals(Optional.of(archivo), service.obtenerFoto(usuario(RolDTO.ADMIN, null, null), DONACION, 0));
        verifyNoInteractions(donacionesApiClient);
    }

    @Test
    void laEntidadVeLaFotoDeSuDonacion() {
        List<DonacionDTO> propias = List.of(donacion());
        when(donacionesApiClient.obtenerDeEntidad(eq(6L), any())).thenReturn(propias);
        entregaConfirmada();

        assertEquals(Optional.of(archivo), service.obtenerFoto(usuario(RolDTO.ENTIDAD_BENEFICIARIA, 6L, null), DONACION, 0));
    }

    @Test
    void elDonanteVeLaFotoDeSuDonacion() {
        List<DonacionDTO> propias = List.of(donacion());
        when(donacionesApiClient.obtenerDePersonaHumana(eq(3L), any())).thenReturn(propias);
        entregaConfirmada();

        assertEquals(Optional.of(archivo), service.obtenerFoto(usuario(RolDTO.DONANTE_HUMANO, null, 3L), DONACION, 0));
    }

    @Test
    void noSeVenFotosDeDonacionesAjenas() {
        when(donacionesApiClient.obtenerDePersonaJuridica(eq(3L), any())).thenReturn(List.of());
        when(donacionesApiClient.obtenerDeEntidad(eq(6L), any())).thenReturn(List.of());

        assertEquals(Optional.empty(), service.obtenerFoto(usuario(RolDTO.DONANTE_JURIDICO, null, 3L), DONACION, 0));
        assertEquals(Optional.empty(), service.obtenerFoto(usuario(RolDTO.ENTIDAD_BENEFICIARIA, 6L, null), DONACION, 0));
        verifyNoInteractions(entregasApiClient);
    }

    @Test
    void usaLaEntregaConfirmadaYNoLaRechazada() {
        when(entregasApiClient.obtenerEntregas(anyInt(), anyInt())).thenReturn(
                paginaEntregas(entrega("e-vieja", "NO_RECIBIDA"), entrega("e-1", "ENTREGADA")));
        when(entregasApiClient.obtenerFoto("e-1", 1)).thenReturn(archivo);

        assertEquals(Optional.of(archivo), service.obtenerFoto(usuario(RolDTO.ADMIN, null, null), DONACION, 1));
    }

    private void entregaConfirmada() {
        when(entregasApiClient.obtenerEntregas(anyInt(), anyInt())).thenReturn(
                paginaEntregas(entrega("e-1", "ENTREGADA")));
        when(entregasApiClient.obtenerFoto("e-1", 0)).thenReturn(archivo);
    }

    private PaginaEntregasDTO paginaEntregas(EntregaDTO... items) {
        PaginaEntregasDTO pagina = new PaginaEntregasDTO();
        pagina.setContent(List.of(items)); // Ajustá al setter real si se llama distinto
        return pagina;
    }

    private UsuarioAutenticado usuario(RolDTO rol, Long entidadId, Long donanteId) {
        return UsuarioAutenticado.builder().rol(rol).entidadId(entidadId).donanteId(donanteId).build();
    }

    private DonacionDTO donacion() {
        DonacionDTO donacion = mock(DonacionDTO.class);
        when(donacion.id()).thenReturn(DONACION);
        return donacion;
    }

    private EntregaDTO entrega(String id, String estado) {
        EntregaDTO entrega = new EntregaDTO();
        entrega.setIdEntrega(id);
        entrega.setIdDonacion(DONACION);
        entrega.setEstado(estado);
        return entrega;
    }
}