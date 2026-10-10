package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

public record EntidadDetalleDTO(
        String nombre,
        String ubicacion,
        Double latitud,
        Double longitud
) {}