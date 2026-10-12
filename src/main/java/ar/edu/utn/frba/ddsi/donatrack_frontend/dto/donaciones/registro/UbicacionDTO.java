package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro;

public record UbicacionDTO(
    String pais,
    String provincia,
    String ciudad,
    String codigoPostal,
    String direccion,
    String latitud,
    String longitud
) {}
