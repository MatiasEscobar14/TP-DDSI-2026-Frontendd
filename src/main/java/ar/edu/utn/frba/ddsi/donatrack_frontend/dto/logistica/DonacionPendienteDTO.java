package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;
public record DonacionPendienteDTO(Long id, String descripcion, Long entidadBeneficiariaId, String entidadBeneficiaria,
        String estado, Double pesoTotalKg, Double volumenTotalM3, Boolean medidasPendientes, Boolean elegibleParaPlanificacion) {}
