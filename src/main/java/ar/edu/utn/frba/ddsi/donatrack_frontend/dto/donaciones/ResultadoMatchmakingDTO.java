package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import java.util.List;

public record ResultadoMatchmakingDTO(
        Long idDonacion,
        List<NecesidadDTO> necesidades
) {}