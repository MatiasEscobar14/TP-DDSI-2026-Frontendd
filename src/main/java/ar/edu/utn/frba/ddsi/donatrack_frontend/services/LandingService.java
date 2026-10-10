package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.EstadisticasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadisticasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.DonacionDestacadaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.ResumenLandingDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientException;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LandingService {

    private static final int CANTIDAD_DESTACADAS = 3;

    private final DonacionesApiClient donacionesApiClient;
    private final EstadisticasApiClient estadisticasApiClient;

    public ResumenLandingDTO obtenerResumen() {
        try {
            EstadisticasDTO estadisticas = estadisticasApiClient.obtenerEstadisticas();
            List<DonacionDTO> recientes = donacionesApiClient.obtener(
                    null, LocalDate.now().minusMonths(1), CANTIDAD_DESTACADAS);

            return new ResumenLandingDTO(true, estadisticas, recientes.stream().map(this::aDestacada).toList());
        } catch (WebClientException e) {
            log.warn("No se pudo obtener el resumen de la landing desde donaciones-service: {}", e.getMessage());
            return new ResumenLandingDTO(false, null, List.of());
        }
    }

    private DonacionDestacadaDTO aDestacada(DonacionDTO donacion) {
        String categoria = donacion.subCategoria() != null ? donacion.subCategoria().categoriaNombre() : null;
        return new DonacionDestacadaDTO(donacion.descripcion(), categoria);
    }
}
