package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

public record CandidataAsignacionDTO(
        Long necesidadId,
        String entidadNombre,
        String descripcionNecesidad,
        String tipo,
        String cantidad
) {}