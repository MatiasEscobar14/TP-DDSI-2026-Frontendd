package ar.edu.utn.frba.ddsi.donatrack_frontend.models.dto;

import ar.edu.utn.frba.ddsi.donatrack_frontend.models.entities.TipoNotificacion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionDTO {
    private Long id;
    private TipoNotificacion tipoNotificacion;
    private String titulo;
    private String mensaje;
    private LocalDate fecha;
    private String tipoNotificacionDescripcion;
}