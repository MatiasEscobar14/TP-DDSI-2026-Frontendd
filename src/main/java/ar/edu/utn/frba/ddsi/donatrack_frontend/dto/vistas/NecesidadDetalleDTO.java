package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

public record NecesidadDetalleDTO(
        String descripcion,
        String categoria,
        String subcategoria,
        String tipo,
        String tipoClase,
        String frecuencia,
        String cantidad,
        String progreso,
        Integer porcentajeCobertura,
        String faltante,
        String periodo,
        boolean completada
) {}
