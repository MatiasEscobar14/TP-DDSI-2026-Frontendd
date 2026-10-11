package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.exceptions.NotFoundException;
import ar.edu.utn.frba.ddsi.donatrack_frontend.models.dto.NotificacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.models.repositories.NotificacionesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NotificacionService {
    @Autowired
    private NotificacionesRepository notificacionesRepository;

    public List<NotificacionDTO> obtenerTodasLasNotificaciones() {
        return this.notificacionesRepository.findAll().stream().map(this::convertirADTO).toList();
    }

    public Optional<NotificacionDTO> obtenerNotificacionPorId(Long id) {
        Notificacion notificacion = intentarRecuperarNotificacion(id);
        return Optional.of(convertirADTO(notificacion));
    }

    private Notificacion intentarRecuperarNotificacion(Long id) {
        Optional<Notificacion> notificacion = notificacionesRepository.findById(id);
        if(notificacion.isEmpty()) {
            throw new NotFoundException("Notificacion", id.toString());
        }
        return notificacion.get();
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