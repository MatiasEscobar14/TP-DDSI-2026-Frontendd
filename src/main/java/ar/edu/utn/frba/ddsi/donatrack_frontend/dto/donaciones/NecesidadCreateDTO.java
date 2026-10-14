package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

public record NecesidadCreateDTO(
        Long subCategoriaId,
        Integer frecuenciaEnDias,
        String descripcion,
        TipoNecesidad tipoNecesidad,
        Integer cantidadRequerida
) {}