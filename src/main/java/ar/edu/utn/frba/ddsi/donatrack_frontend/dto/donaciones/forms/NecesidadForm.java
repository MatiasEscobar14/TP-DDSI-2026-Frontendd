package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.forms;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.TipoNecesidad;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class NecesidadForm {
    // Solo para volver a mostrar el formulario: al back se manda la subcategoría
    private Long categoriaId;
    private Long subCategoriaId;
    private TipoNecesidad tipoNecesidad;
    private Integer frecuenciaEnDias;
    private Integer cantidadRequerida;
    private String descripcion;
}