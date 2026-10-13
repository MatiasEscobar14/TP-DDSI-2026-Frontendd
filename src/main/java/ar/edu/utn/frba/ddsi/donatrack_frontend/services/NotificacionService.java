package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.notificaciones.NotificacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.notificaciones.NotificacionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionesApiClient notificacionesApiClient;

    public List<NotificacionDTO> obtenerTodasLasNotificaciones() {
        return notificacionesApiClient.obtener();
    }

    public NotificacionDTO obtenerNotificacionPorId(Long id) {
        return notificacionesApiClient.obtenerPorId(id);
    }
}