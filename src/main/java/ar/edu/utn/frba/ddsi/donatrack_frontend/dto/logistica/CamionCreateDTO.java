package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

import lombok.Data;

@Data
public class CamionCreateDTO {
    private String patente;
    private Double capacidadCarga;
    private Double capacidadVolumen;
    private Double altura;
}