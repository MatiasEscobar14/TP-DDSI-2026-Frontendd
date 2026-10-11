package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

public record EntidadAsignadaDTO(
        Long id,
        String razonSocial,
        String ciudad,
        String provincia,
        Double latitud,
        Double longitud
) {}