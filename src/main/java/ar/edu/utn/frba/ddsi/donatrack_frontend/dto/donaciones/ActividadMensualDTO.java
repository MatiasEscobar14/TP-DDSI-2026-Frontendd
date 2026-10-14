package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

public record ActividadMensualDTO(
        int anio,
        int mes,
        long donaciones,
        long entregadas
) {}