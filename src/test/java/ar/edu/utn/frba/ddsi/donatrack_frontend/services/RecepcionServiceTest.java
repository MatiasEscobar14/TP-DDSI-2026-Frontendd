package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.RecepcionesApiClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RecepcionServiceTest {

    private static final Long DONACION = 24L;

    private RecepcionesApiClient recepcionesApiClient;
    private RecepcionService service;

    private final ResponseEntity<byte[]> archivo = ResponseEntity.ok(new byte[]{1});

    @BeforeEach
    void setUp() {
        recepcionesApiClient = mock(RecepcionesApiClient.class);
        service = new RecepcionService(recepcionesApiClient);
    }

    @Test
    void devuelveLaFotoDeLaRecepcion() {
        when(recepcionesApiClient.obtenerFoto(DONACION, 1)).thenReturn(archivo);

        assertEquals(Optional.of(archivo), service.obtenerFoto(DONACION, 1));
    }

    @Test
    void sinRecepcionConfirmadaNoHayFoto() {
        when(recepcionesApiClient.obtenerFoto(DONACION, 0)).thenThrow(
                WebClientResponseException.create(HttpStatus.NOT_FOUND.value(), "Not Found", null, null, null));

        assertEquals(Optional.empty(), service.obtenerFoto(DONACION, 0));
    }
}
