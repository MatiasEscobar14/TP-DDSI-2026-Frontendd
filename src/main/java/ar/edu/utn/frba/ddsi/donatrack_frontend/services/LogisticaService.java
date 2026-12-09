package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.CamionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.EntregasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.PaginaEntregasDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientException;

import java.util.List;
import java.util.Optional;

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
        PaginaEntregasDTO pagina = entregasApiClient.obtenerEntregas(0, 100);
        if (pagina == null || pagina.getContent() == null) {
            throw new IllegalStateException("Respuesta de entregas sin contenido");
        }
        return pagina.getContent().stream()
                .filter(e -> "EN_TRASLADO".equals(e.getEstado()))
                .count();
    }
    public List<CamionDTO> obtenerCamiones() {
        try {
            return camionesApiClient.obtenerCamiones();
        } catch (WebClientException e) {
            log.warn("No se pudo obtener la lista de camiones desde logistica-service: {}", e.getMessage());
            return List.of();
        }
    }
    
    public Optional<CamionDTO> obtenerCamionPorPatente(String patente) {
        if (patente == null || patente.isBlank()) {
            return Optional.empty();
        }
        String buscada = patente.trim();
        return obtenerCamiones().stream()
                .filter(c -> c.getPatente() != null && c.getPatente().trim().equalsIgnoreCase(buscada))
                .findFirst();
    }

    public PaginaEntregasDTO obtenerEntregas(int page, int size) {
        try {
            return entregasApiClient.obtenerEntregas(page, size);
        } catch (WebClientException e) {
            log.warn("No se pudo obtener la lista de entregas desde logistica-service: {}", e.getMessage());
            return new PaginaEntregasDTO();
        }
    }
    public void crearCamion(ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionCreateDTO camionDTO) {
        try {
            camionesApiClient.crearCamion(camionDTO);
        } catch (WebClientException e) {
            log.error("No se pudo registrar el camión en logistica-service: {}", e.getMessage());
            throw e;
        }
    }
    public void eliminarCamion(String patente) {
        try {
            camionesApiClient.eliminarCamion(patente); 
        } catch (WebClientException e) {
            log.error("No se pudo eliminar el camión con patente {}: {}", patente, e.getMessage());
            throw e;
        }
    }
    public void volverAPendiente(String idEntrega, String observacion, String usuarioResponsable) {
        try {
            entregasApiClient.volverAPendiente(idEntrega, observacion, usuarioResponsable);
        } catch (WebClientException e) {
            log.error("No se pudo volver a pendiente la entrega {}: {}", idEntrega, e.getMessage());
            throw e;
        }
    }
}