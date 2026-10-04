package ar.edu.utn.frba.ddsi.donatrack_frontend.service_Logistica.dto;

import lombok.Data;

@Data
public class CamionDTO {
    private String id;
    private String patente;
    private String conductor;
    private String descripcionDonacion;
    private String estado;
    private String eta;
    private String entidadDestino;      
    private Double latitud;
    private Double longitud;
}