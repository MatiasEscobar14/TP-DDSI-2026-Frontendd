package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

public record EncabezadoEntidadDTO(
        String nombre,
        long donacionesAsignadas,
        long recibidas,
        long enTraslado,
        int necesidadesPendientes
) {}
