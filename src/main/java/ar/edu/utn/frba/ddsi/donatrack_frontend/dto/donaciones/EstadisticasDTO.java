package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

public record EstadisticasDTO(
        long donacionesTotales,
        long donacionesEntregadas,
        long donacionesEsteMes,
        long donantes,
        long entidadesBeneficiarias
) {}