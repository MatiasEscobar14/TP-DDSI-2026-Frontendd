package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

public record SubCategoriaDTO(
        Long id,
        String nombre,
        Long categoriaId,
        String categoriaNombre
) {}
