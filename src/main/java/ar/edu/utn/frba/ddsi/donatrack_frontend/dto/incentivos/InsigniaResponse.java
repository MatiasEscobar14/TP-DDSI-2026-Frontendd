package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos;

import java.time.LocalDate;

public record InsigniaResponse(
        String nombre,
        String descripcion,
        LocalDate fechaOtorgamiento
) {
}
