package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

/**
 * Datos del encabezado de las vistas del donante (fragments/donante-encabezado).
 * Las métricas cuentan todas las donaciones del donante, sin los filtros de la vista.
 */
public record EncabezadoDonanteDTO(
        String nombre,
        long donacionesTotales,
        long entregadas,
        long enTraslado
) {}
