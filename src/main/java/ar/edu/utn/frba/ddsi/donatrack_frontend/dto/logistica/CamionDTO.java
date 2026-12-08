package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

@Data
public class CamionDTO {

    private String idCamion;
    private String id;
    private String codigo;
    private String patente;

    @JsonAlias({"nombreConductor", "nombreChofer"})
    private String conductor;

    private Boolean disponibleParaPlanificacion;
    private Double capacidadVolumen;
    private Double altura;
    private Double capacidadCarga;
    private Boolean estaEnDeposito;
    private String chofer;
    private String descripcionDonacion;
    private String estado;
    private String eta;
    private String entidadDestino;
    private Double latitud;
    private Double longitud;
    private String camionPatente;

    public String getId() {
        return idCamion != null ? idCamion : id;
    }

    public String getIdCamion() {
        return idCamion != null ? idCamion : id;
    }

    public String getConductor() {
        return conductor != null ? conductor : chofer;
    }
}