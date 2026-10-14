package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.ContactoDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.UbicacionDTO;

import java.util.List;

public record EntidadDTO(
        Long id,
        String razonSocial,
        UbicacionDTO ubicacion,
        List<ContactoDTO> contactosRepresentantes,
        Integer necesidadesPendientes
) {}
