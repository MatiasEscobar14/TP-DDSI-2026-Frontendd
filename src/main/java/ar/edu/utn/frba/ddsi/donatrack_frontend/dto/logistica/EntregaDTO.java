package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EntregaDTO {

    // Campo principal compatible con Thymeleaf (${entrega.id})
    private String id;

    @JsonAlias({"idEntrega", "_id"})
    public void setIdEntrega(String idEntrega) {
        this.id = idEntrega;
    }

    private String estado;
    private String descripcionDonacion;
    private CamionDTO camionResponsable;
    private String conductor;
    private List<HistorialEstadoEntregaDTO> historialEstados;
    private String camionPatente;
}