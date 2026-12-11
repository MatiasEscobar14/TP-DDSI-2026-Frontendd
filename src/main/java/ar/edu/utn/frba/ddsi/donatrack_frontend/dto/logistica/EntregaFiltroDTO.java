package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

public record EntregaFiltroDTO(
        String id,
        String estado,
        String rutaId,
        Integer ordenParada,
        String patenteCamion,
        String conductor,
        Double pesoKg
) {
}