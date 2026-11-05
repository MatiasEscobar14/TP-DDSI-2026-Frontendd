package ar.edu.utn.frba.ddsi.donatrack_frontend.services;


import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.incentivos.IncentivosApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IncentivosService {

    private final IncentivosApiClient incentivosApiClient;

    public List<MisionResponse> obtenerMisiones(UsuarioAutenticado usuario, EstadoMision estado) {
        return incentivosApiClient.obtenerMisiones(usuario).stream()
                .filter(m -> m.estado() == estado)
                .toList();
    }

    public List<InsigniaResponse> obtenerInsignias(UsuarioAutenticado usuario) {
        return incentivosApiClient.obtenerInsignias(usuario);
    }
}
