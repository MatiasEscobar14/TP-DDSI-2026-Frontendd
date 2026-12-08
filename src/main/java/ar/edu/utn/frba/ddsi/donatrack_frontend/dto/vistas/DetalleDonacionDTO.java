package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

import java.util.List;

/**
 * Donacion lista para mostrar: la usan las cards, la tabla de gestion y el modal de detalle
 * (se serializa en data-detalle, ver /js/detalle-donacion.js).
 * titulo: descripcion + subcategoria
 * donante: solo se completa en las vistas autenticadas.
 * recepcion: solo se completa en el panel de la entidad, cuando confirmó la recepción con fotos.
 */
public record DetalleDonacionDTO(
        Long id,
        String titulo,
        String descripcion,
        String categoria,
        String subcategoria,
        String estado,
        String estadoClase,
        String fechaRegistro,
        String registradoPor,
        String donante,
        List<BienDetalleDTO> bienes,
        List<PasoHistorialDTO> historial,
        EntidadDetalleDTO entidad,
        boolean enMapa,
        RecepcionDetalleDTO recepcion
) {}
