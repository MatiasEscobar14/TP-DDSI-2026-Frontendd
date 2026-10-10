package ar.edu.utn.frba.ddsi.donatrack_frontend.models.repositories;

import ar.edu.utn.frba.ddsi.donatrack_frontend.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.models.entities.TipoNotificacion;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class NotificacionesRepository {
    private final List<Notificacion> notificaciones = new ArrayList<>();
    private Long nextNotificacionId = 1L;

    public NotificacionesRepository() {
        inicializarDatos();
    }

    public List<Notificacion> findAll() {
        return this.notificaciones;
    }

    public Optional<Notificacion> findById(Long id) {
        return notificaciones.stream()
                .filter(notificacion -> notificacion.getId().equals(id))
                .findFirst();
    }

    private void inicializarDatos() {
        // Notificacion 1: Nueva Donación Recibida
        Notificacion notificacion1 = new Notificacion();
        notificacion1.setId(nextNotificacionId++);
        notificacion1.setTipoNotificacion(TipoNotificacion.NUEVA_DONACION);
        notificacion1.setTitulo("Nueva Donación Recibida");
        notificacion1.setMensaje("La entidad: Community Kitchen Network realizó una donación.");
        notificacion1.setFecha(LocalDate.of(2026, 4, 1));
        notificaciones.add(notificacion1);

        // Notificacion 2: Donación En Traslado
        Notificacion notificacion2 = new Notificacion();
        notificacion2.setId(nextNotificacionId++);
        notificacion2.setTipoNotificacion(TipoNotificacion.EN_TRASLADO);
        notificacion2.setTitulo("Donación En Traslado");
        notificacion2.setMensaje("Una de tus donaciones está en camino.");
        notificacion2.setFecha(LocalDate.of(2026, 3, 31));
        notificaciones.add(notificacion2);

        // Notificacion 3: Donación Entregada
        Notificacion notificacion3 = new Notificacion();
        notificacion3.setId(nextNotificacionId++);
        notificacion3.setTipoNotificacion(TipoNotificacion.ENTREGADA);
        notificacion3.setTitulo("Donación Entregada");
        notificacion3.setMensaje("Tu donación fue entregada en destino.");
        notificacion3.setFecha(LocalDate.of(2026, 3, 30));
        notificaciones.add(notificacion3);
    }
}
