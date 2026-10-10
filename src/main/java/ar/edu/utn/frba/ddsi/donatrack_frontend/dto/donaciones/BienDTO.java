package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import java.time.LocalDate;

public record BienDTO(
        Long id,
        String descripcion,
        String categoria,
        String subCategoria,
        Boolean estaUsado,
        LocalDate fechaVencimiento,
        Unidad unidad,
        Integer cantidad,
        String fotoUrl
) {}