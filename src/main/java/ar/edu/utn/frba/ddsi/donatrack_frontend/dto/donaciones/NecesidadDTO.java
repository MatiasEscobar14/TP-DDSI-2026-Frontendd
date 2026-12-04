package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import java.time.LocalDate;

public record NecesidadDTO(
        Long id,
        String descripcion,
        TipoNecesidad tipoNecesidad,
        Boolean completada,
        Integer frecuenciaEnDias,
        Integer cantidadRequerida,
        Integer cantidadSatisfecha,
        SubCategoriaDTO subCategoria,
        Long entidadBeneficiariaId,
        String entidadBeneficiaria,
        // Solo en recurrentes: inicio del período vigente
        LocalDate fechaInicioPeriodo
) {}