package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro;

import java.util.List;

public record EntidadCreateDTO(
    String razonSocial,
    UbicacionDTO ubicacion,
    List<ContactoDTO> contactosRepresentantes
) {}
