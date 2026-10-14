package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

public record NecesidadDTO(
        Long id,
        String descripcion,
        TipoNecesidad tipoNecesidad,
        Boolean completada,
        Integer frecuenciaEnDias,
        Integer cantidadRequerida,
        SubCategoriaDTO subCategoria,
        Long entidadBeneficiariaId,
        String entidadBeneficiaria
) {}