package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

public record CambioEstadoDonacionDTO(
        EstadoDonacion nuevoEstado,
        String observacion,
        String usuarioResponsable
) {}