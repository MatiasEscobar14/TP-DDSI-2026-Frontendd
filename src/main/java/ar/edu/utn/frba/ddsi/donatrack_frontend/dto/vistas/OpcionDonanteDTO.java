package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

/**
 * Opcion del selector de donante. valor identifica tipo e id (lo arma y lo interpreta AdminDonacionesService).
 */
public record OpcionDonanteDTO(
        String valor,
        String nombre
) {}
