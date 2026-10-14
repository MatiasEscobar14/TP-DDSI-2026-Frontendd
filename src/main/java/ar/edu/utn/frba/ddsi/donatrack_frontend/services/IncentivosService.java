package ar.edu.utn.frba.ddsi.donatrack_frontend.services;


import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.incentivos.IncentivosApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IncentivosService {

    private final IncentivosApiClient incentivosApiClient;

    public List<MisionResponse> obtenerMisiones(long donanteId, EstadoMision estado) {
        return incentivosApiClient.obtenerMisiones(donanteId).stream()
                .filter(m -> m.estado() == estado)
                .toList();
    }

    public List<InsigniaResponse> obtenerInsignias(long donanteId) {
        return incentivosApiClient.obtenerInsignias(donanteId);
    }
}
