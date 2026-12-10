package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.LocalDateTime;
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
    private Long idDonacion;
    private String descripcionDonacion;
    private LocalDateTime fechaEntrega;
    private List<FotoEntregaDTO> fotos;
    private CamionDTO camionResponsable;
    private String conductor;
    private List<HistorialEstadoEntregaDTO> historialEstados;
    private String camionPatente;
    private String idCamion;

    // Logística a veces informa la patente suelta y otras dentro del camión responsable
    public String getPatenteCamion() {
        if (camionPatente != null && !camionPatente.isBlank()) {
            return camionPatente;
        }
        return camionResponsable != null ? camionResponsable.getPatente() : null;
    }
}