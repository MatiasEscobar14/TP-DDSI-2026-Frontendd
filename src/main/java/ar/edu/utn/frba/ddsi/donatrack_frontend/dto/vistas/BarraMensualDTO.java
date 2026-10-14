package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

/**
 * Un mes del gráfico de actividad del encabezado admin.
 * Los altos son porcentajes (0 a 100) relativos al mayor valor del gráfico.
 */
public record BarraMensualDTO(
        String mes,
        String mesConAnio,
        long donaciones,
        long entregadas,
        int altoDonaciones,
        int altoEntregadas
) {}
