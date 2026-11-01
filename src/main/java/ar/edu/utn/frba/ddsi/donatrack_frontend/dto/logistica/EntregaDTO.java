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
        System.out.println(">>> ID RECIBIDO DEL BACKEND: " + idEntrega);
        this.id = idEntrega;
    }

    // Método getter opcional por si alguna parte de tu código sigue pidiendo idEntrega
    public String getIdEntrega() {
        return this.id;
    }

    private String estado;
    private String descripcionDonacion;
    private CamionDTO camionResponsable;
    private String conductor;
    private List<HistorialEstadoEntregaDTO> historialEstados;
    private String camionPatente;
}