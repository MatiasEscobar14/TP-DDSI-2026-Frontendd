package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

@Data
public class CamionDTO {
    @JsonAlias({"idCamion"})
    private String id;
    private String patente;
    @JsonAlias({"conductor", "nombreConductor", "chofer", "nombreChofer"})
    private String conductor;
    private String descripcionDonacion;
    private String estado;
    private String eta;
    private String entidadDestino;      
    private Double latitud;
    private Double longitud;
    private Boolean estaEnDeposito;
    private String camionPatente;
}