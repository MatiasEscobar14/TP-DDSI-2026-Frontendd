package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import java.util.List;

public record DonacionCreateDTO(
        String descripcion,
        List<BienCreateDTO> bienes,
        Long donanteHumanoId,
        Long donanteJuridicoId
) {}
