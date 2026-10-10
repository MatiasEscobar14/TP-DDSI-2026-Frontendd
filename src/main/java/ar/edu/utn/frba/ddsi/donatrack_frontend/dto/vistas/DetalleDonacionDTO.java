package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

import java.util.List;

/**
 * Donacion lista para mostrar: la usan la card y el modal de detalle (se serializa en data-detalle,
 * ver /js/detalle-donacion.js).
 */
public record DetalleDonacionDTO(
        String titulo,
        String categoria,
        String subcategoria,
        String estado,
        String estadoClase,
        String fechaRegistro,
        List<BienDetalleDTO> bienes,
        List<PasoHistorialDTO> historial,
        EntidadDetalleDTO entidad,
        boolean enMapa
) {}