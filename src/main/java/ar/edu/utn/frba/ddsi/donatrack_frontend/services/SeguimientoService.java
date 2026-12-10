package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientException;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Donaciones en camino (EN_TRASLADO) del usuario para la pantalla de seguimiento,
 * como las entregas de logística que las transportan (de ahí sale la patente del camión).
 * Las donaciones se consultan primero para restringir las entregas a las propias del usuario.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeguimientoService {

    private static final DonacionFiltroDTO FILTRO_EN_TRASLADO =
            new DonacionFiltroDTO(EstadoDonacion.EN_TRASLADO, null, null, null, null, null);

    private final DonacionesApiClient donacionesApiClient;
    private final LogisticaService logisticaService;

    public List<EntregaDTO> enCaminoDelDonante(RolDTO rol, Long donanteId) {
        return enCamino(() -> rol == RolDTO.DONANTE_JURIDICO
                ? donacionesApiClient.obtenerDePersonaJuridica(donanteId, FILTRO_EN_TRASLADO)
                : donacionesApiClient.obtenerDePersonaHumana(donanteId, FILTRO_EN_TRASLADO));
    }

    public List<EntregaDTO> enCaminoDeEntidad(Long entidadId) {
        return enCamino(() -> donacionesApiClient.obtenerDeEntidad(entidadId, FILTRO_EN_TRASLADO));
    }

    private List<EntregaDTO> enCamino(Supplier<List<DonacionDTO>> propias) {
        List<DonacionDTO> donaciones;
        try {
            donaciones = propias.get();
        } catch (WebClientException e) {
            log.warn("No se pudieron obtener las donaciones en traslado: {}", e.getMessage());
            return List.of();
        }
        if (donaciones == null) {
            return List.of();
        }
        Set<Long> ids = donaciones.stream()
                .filter(d -> d.estado() == EstadoDonacion.EN_TRASLADO)
                .map(DonacionDTO::id)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return logisticaService.obtenerEntregasEnTraslado(ids);
    }
}
