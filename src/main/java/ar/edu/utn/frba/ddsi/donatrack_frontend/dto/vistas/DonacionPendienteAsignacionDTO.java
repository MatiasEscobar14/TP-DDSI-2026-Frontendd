package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

import java.util.List;

public record DonacionPendienteAsignacionDTO(
        Long id,
        String titulo,
        String descripcion,
        String donante,
        boolean procesada,
        List<CandidataAsignacionDTO> candidatas
) {}
