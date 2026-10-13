package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import java.time.LocalDate;

/**
 * indiceFoto: posicion de la foto del bien en la parte "fotos" del request multipart (null si no tiene).
 */
public record BienCreateDTO(
        String descripcion,
        Long subCategoriaId,
        Boolean estaUsado,
        LocalDate fechaVencimiento,
        Unidad unidad,
        Integer cantidad,
        Integer indiceFoto
) {}
