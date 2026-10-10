package ar.edu.utn.frba.ddsi.donatrack_frontend.models.entities;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class Notificacion {
    private Long id;
    private TipoNotificacion tipoNotificacion;
    private String titulo;
    private String mensaje;
    private LocalDate fecha;
}
