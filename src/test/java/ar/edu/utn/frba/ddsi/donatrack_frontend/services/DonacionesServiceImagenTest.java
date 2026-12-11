package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.CategoriasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.RecepcionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.BienDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.PaginaDonacionesDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DonacionesServiceImagenTest {

    private static final String ARCHIVO = "5ff7b4e3-a9f7-49f6-8a78-aed70cbfd627.png";

    private DonacionesApiClient donacionesApiClient;
    private DonacionesService service;

    @BeforeEach
    void setUp() {
        donacionesApiClient = mock(DonacionesApiClient.class);
        service = new DonacionesService(donacionesApiClient, mock(CategoriasApiClient.class), mock(RecepcionesApiClient.class));
    }

    @Test
    void laFotoDelBienSePideAlFrontAunqueDonacionesGuardeSuHostInterno() {
        assertEquals("/donaciones/imagenes/" + ARCHIVO,
                fotoDelBien("http://localhost:8080/donaciones-service/images/" + ARCHIVO));
    }

    @Test
    void sinFotoOConUrlAjenaNoSeMuestraNada() {
        assertNull(fotoDelBien(null));
        assertNull(fotoDelBien("https://otro-sitio.com/foto.png"));
        assertNull(fotoDelBien("http://localhost:8080/donaciones-service/images/../secreto"));
    }

    @Test
    void devuelveLaFotoQueSirveDonaciones() {
        ResponseEntity<byte[]> foto = ResponseEntity.ok(new byte[]{1});
        when(donacionesApiClient.obtenerImagen(ARCHIVO)).thenReturn(foto);

        assertEquals(Optional.of(foto), service.obtenerImagen(ARCHIVO));
    }

    @Test
    void rechazaNombresQueNoSonDeDonacionesSinConsultarlas() {
        assertEquals(Optional.empty(), service.obtenerImagen("../application.properties"));
        assertEquals(Optional.empty(), service.obtenerImagen("a/b.png"));
        verify(donacionesApiClient, never()).obtenerImagen(anyString());
    }

    @Test
    void siDonacionesNoTieneLaFotoNoHayFoto() {
        when(donacionesApiClient.obtenerImagen(ARCHIVO)).thenThrow(
                WebClientResponseException.create(HttpStatus.NOT_FOUND.value(), "Not Found", null, null, null));

        assertEquals(Optional.empty(), service.obtenerImagen(ARCHIVO));
    }

    private String fotoDelBien(String fotoUrl) {
        DonacionDTO donacion = mock(DonacionDTO.class);
        when(donacion.id()).thenReturn(7L);
        when(donacion.estado()).thenReturn(EstadoDonacion.EN_DEPOSITO);
        when(donacion.bienes()).thenReturn(List.of(new BienDTO(1L, "Arroz", null, null, false, null, null, 10, fotoUrl)));
        PaginaDonacionesDTO pagina = new PaginaDonacionesDTO(List.of(donacion), 0, 10, 1L, 1, true, true);
        return service.mapearDetalles(pagina).get(0).bienes().get(0).foto();
    }
}
