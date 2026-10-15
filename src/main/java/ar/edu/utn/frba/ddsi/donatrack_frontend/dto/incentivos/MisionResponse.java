package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos;

import java.time.LocalDateTime;

public record MisionResponse(
        Long misionId,
        String nombre,
        EstadoMision estado,
        Integer progresoActual,
        LocalDateTime fechaInicio,
        LocalDateTime fechaCompletada
) {}
