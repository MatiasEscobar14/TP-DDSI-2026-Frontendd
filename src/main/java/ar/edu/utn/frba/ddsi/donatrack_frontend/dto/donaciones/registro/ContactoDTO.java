package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro;

public record ContactoDTO(
    String detalle,
    String tipoContacto,
    Boolean esPredeterminado
) {}
