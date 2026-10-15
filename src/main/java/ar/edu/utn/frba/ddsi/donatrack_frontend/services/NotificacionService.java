package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.notificaciones.NotificacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.notificaciones.NotificacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.exceptions.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionesApiClient notificacionesApiClient;

    public List<NotificacionDTO> obtenerTodasLasNotificaciones() {
        return notificacionesApiClient.obtener();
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