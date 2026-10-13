package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

/**
 * requiereEstado: sus bienes indican si son nuevos o usados
 * perecedera: sus bienes llevan fecha de vencimiento
 */
public record CategoriaDTO(
        Long id,
        String nombre,
        Boolean requiereEstado,
        Boolean perecedera
) {}
