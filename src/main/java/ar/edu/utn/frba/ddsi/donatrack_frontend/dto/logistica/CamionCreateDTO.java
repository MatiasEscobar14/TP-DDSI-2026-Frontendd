package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

import lombok.Data;

@Data
public class CamionCreateDTO {
    private String patente;
    private Double capacidadKilos;
    private Double volumenM3;
    private Double alturaM;

}