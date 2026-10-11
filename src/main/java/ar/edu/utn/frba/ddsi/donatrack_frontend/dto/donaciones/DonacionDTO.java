package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import java.time.LocalDateTime;
import java.util.List;

public record DonacionDTO(
        Long id,
        SubCategoriaDTO subCategoria,
        String descripcion,
        List<BienDTO> bienes,
        String nombreDonante,
        EstadoDonacion estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaUltimaModificacion,
        List<HistorialEstadoDonacionDTO> historialEstados,
        EntidadAsignadaDTO entidadAsignada
) {}
