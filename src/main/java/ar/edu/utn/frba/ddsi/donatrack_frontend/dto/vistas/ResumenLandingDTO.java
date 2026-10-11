package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadisticasDTO;

import java.util.List;

/**
 * Si el servicio de donaciones no responde disponible = false, estadisticas = null
 * y la vista muestra la pagina sin metricas.
 */
public record ResumenLandingDTO(
        boolean disponible,
        EstadisticasDTO estadisticas,
        List<DonacionDTO> destacadas
) {}
