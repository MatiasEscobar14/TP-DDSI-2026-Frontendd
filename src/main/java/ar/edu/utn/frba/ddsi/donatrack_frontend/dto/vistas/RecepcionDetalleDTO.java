package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

import java.util.List;

public record RecepcionDetalleDTO(
        String fecha,
        List<FotoRecepcionDTO> fotos
) {}
