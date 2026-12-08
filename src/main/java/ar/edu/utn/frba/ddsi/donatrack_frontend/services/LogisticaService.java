package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.CamionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.EntregasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogisticaService {

    private final CamionesApiClient camionesApiClient;
    private final EntregasApiClient entregasApiClient;

    // El panel debe distinguir un servicio caído de una flota vacía.
    public List<CamionDTO> obtenerCamionesParaPanel() {
        List<CamionDTO> camiones = camionesApiClient.obtenerCamiones();
        if (camiones == null) throw new IllegalStateException("Respuesta de camiones sin contenido");
        return camiones;
    }

    public long obtenerEntregasEnTraslado() {
        List<EntregaDTO> entregas = entregasApiClient.obtenerEntregas();
        if (entregas == null) throw new IllegalStateException("Respuesta de entregas sin contenido");
        return entregas.stream().filter(e -> "EN_TRASLADO".equals(e.getEstado())).count();
    }

    public List<CamionDTO> obtenerCamiones() {
        try {
            return camionesApiClient.obtenerCamiones();
        } catch (WebClientException e) {
            log.warn("No se pudo obtener la lista de camiones desde logistica-service: {}", e.getMessage());
            return List.of();
        }
    }

    public List<EntregaDTO> obtenerEntregas() {
        try {
            return entregasApiClient.obtenerEntregas();
        } catch (WebClientException e) {
            log.warn("No se pudo obtener la lista de entregas desde logistica-service: {}", e.getMessage());
            return List.of();
        }
    }
}