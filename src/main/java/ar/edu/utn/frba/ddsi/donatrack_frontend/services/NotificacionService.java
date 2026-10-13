package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.notificaciones.NotificacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.notificaciones.NotificacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.exceptions.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionesApiClient notificacionesApiClient;

    // Temporal: cuando exista el login, el contacto sale del usuario autenticado
    @Value("${notificaciones.contacto-demo}")
    private String contactoDemo;

    public List<NotificacionDTO> obtenerTodasLasNotificaciones() {
        return notificacionesApiClient.obtener(contactoDemo);
    }

    /**
     * El back responde 200 sin cuerpo cuando el id no existe, por eso se valida el null.
     */
    public NotificacionDTO obtenerNotificacionPorId(Long id) {
        NotificacionDTO notificacion = notificacionesApiClient.obtenerPorId(id);
        if (notificacion == null) {
            throw new NotFoundException("Notificacion", id.toString());
        }
        return notificacion;
    }
}