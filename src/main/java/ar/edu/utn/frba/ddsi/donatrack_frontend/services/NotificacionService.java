package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.notificaciones.NotificacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.notificaciones.NotificacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.exceptions.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionesApiClient notificacionesApiClient;

    public List<NotificacionDTO> obtenerTodasLasNotificaciones() {
        return notificacionesApiClient.obtener();
    }

    /**
     * Las mas nuevas primero. Si el servicio no responde devuelve una lista vacia para no romper la pagina que las muestra.
     */
    public List<NotificacionDTO> obtenerRecientes(int cantidad) {
        try {
            return notificacionesApiClient.obtener().stream()
                    .sorted(Comparator.comparing(NotificacionDTO::getFecha,
                            Comparator.nullsLast(Comparator.reverseOrder())))
                    .limit(cantidad)
                    .toList();
        } catch (WebClientException e) {
            log.warn("No se pudieron obtener las notificaciones desde notificaciones-service: {}", e.getMessage());
            return List.of();
        }
    }

    /**
     * El back responde 404 si no existe o es de otro usuario.
     */
    public NotificacionDTO obtenerNotificacionPorId(Long id) {
        try {
            NotificacionDTO notificacion = notificacionesApiClient.obtenerPorId(id);
            if (notificacion == null) {
                throw new NotFoundException("Notificacion", id.toString());
            }
            return notificacion;
        } catch (WebClientResponseException.NotFound ex) {
            throw new NotFoundException("Notificacion", id.toString());
        }
    }
}