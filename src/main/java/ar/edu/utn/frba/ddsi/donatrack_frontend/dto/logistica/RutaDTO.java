package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;
import java.util.List;
public record RutaDTO(String id, String truckId, String camionId, String camionCodigo, String conductor, String estado,
        String fechaPlanificacion, String fechaInicio, Boolean enCurso, List<ParadaDTO> paradas) {
    public record ParadaDTO(Integer orden, String idEntrega, Long idDonacion, Long entidadBeneficiariaId,
            String entidadBeneficiaria, String direccion, String latitud, String longitud, String estado) {}
}
