package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

import lombok.Data;

@Data
public class CamionDTO {
    private String idCamion;
    private String codigo;
    private String conductor;
    private Boolean disponibleParaPlanificacion;
    private Double capacidadVolumen;
    private Double altura;
    private Double capacidadCarga;
    private Boolean estaEnDeposito;
    private String patente;
    private String chofer;
    private String descripcionDonacion;
    private String estado;
    private String eta;
    private String entidadDestino;      
    private Double latitud;
    private Double longitud;
    // Accesores usados por la vista existente, incluidos sus atributos del modal.
    public String getId() { return idCamion; }
    public String getConductor() { return conductor != null ? conductor : chofer; }
}
