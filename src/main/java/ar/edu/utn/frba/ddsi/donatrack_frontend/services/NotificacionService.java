package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.models.dto.NotificacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.models.repositories.NotificacionesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificacionService {
    @Autowired
    private NotificacionesRepository notificacionesRepository;

    public List<NotificacionDTO> obtenerTodasLasNotificaciones() {
        return this.notificacionesRepository.findAll().stream().map(this::convertirADTO).toList();
    }

    private NotificacionDTO convertirADTO(Notificacion notificacion) {
        NotificacionDTO dto = new NotificacionDTO();
        dto.setId(notificacion.getId());
        dto.setTipoNotificacion(notificacion.getTipoNotificacion());
        dto.setTitulo(notificacion.getTitulo());
        dto.setMensaje(notificacion.getMensaje());
        dto.setFecha(notificacion.getFecha());
        dto.setTipoNotificacionDescripcion(notificacion.getTipoNotificacion().toString());
        return dto;
    }
}