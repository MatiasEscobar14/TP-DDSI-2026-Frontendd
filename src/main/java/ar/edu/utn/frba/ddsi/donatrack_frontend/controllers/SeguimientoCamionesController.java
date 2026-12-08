package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.LogisticaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Endpoints JSON que usan las vistas de seguimiento (donante y entidad) para
 * consultar en vivo la posición de un camión por su patente.
 * Se exponen bajo el prefijo de cada rol para respetar las reglas de SecurityConfig.
 */
@Controller
@RequiredArgsConstructor
public class SeguimientoCamionesController {

    private final LogisticaService logisticaService;

    @GetMapping({
            "/donante/seguimiento/camiones/{patente}",
            "/entidad/seguimiento/camiones/{patente}"
    })
    @ResponseBody
    public ResponseEntity<CamionDTO> obtenerCamion(@PathVariable String patente) {
        return logisticaService.obtenerCamionPorPatente(patente)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
