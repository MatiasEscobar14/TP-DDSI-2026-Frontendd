package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.RecepcionesApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Optional;

// Las fotos de recepción son públicas: se muestran también en el listado de donaciones sin login
@Service
@RequiredArgsConstructor
public class RecepcionService {

    private final RecepcionesApiClient recepcionesApiClient;

    // Vacío si la donación no tiene una recepción confirmada o no existe esa foto
    public Optional<ResponseEntity<byte[]>> obtenerFoto(Long idDonacion, int indice) {
        try {
            return Optional.ofNullable(recepcionesApiClient.obtenerFoto(idDonacion, indice));
        } catch (WebClientResponseException.NotFound ex) {
            return Optional.empty();
        }
    }
}
