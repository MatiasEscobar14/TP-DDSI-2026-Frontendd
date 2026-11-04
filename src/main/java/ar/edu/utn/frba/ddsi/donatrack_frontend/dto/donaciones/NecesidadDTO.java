package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

public record NecesidadDTO(
        Long id,
        String descripcion,
        TipoNecesidad tipoNecesidad, // O podés usar el Enum si lo compartís en common-lib
        Boolean completada,
        Integer frecuenciaEnDias,
        Integer cantidadRequerida,
        Integer cantidadSatisfecha,
        SubCategoriaDTO subCategoria,
        Long entidadBeneficiariaId,
        String entidadBeneficiaria
) {}