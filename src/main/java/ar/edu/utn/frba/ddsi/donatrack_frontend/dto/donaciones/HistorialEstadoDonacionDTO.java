package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import java.time.LocalDateTime;

public record HistorialEstadoDonacionDTO(
        EstadoDonacion estadoAnterior,
        EstadoDonacion estadoNuevo,
        LocalDateTime fechaCambio,
        String observacion,
        String usuarioResponsable
) {}