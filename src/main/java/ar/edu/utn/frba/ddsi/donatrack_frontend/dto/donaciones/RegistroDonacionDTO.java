package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import java.util.List;

/**
 * Resultado de registrar una carga: las donaciones en las que la segmento el back.
 */
public record RegistroDonacionDTO(
        Long id,
        List<DonacionDTO> donaciones
) {}
