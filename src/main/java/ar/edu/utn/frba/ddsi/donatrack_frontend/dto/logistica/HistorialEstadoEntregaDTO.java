package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

import lombok.Data;

@Data
public class HistorialEstadoEntregaDTO {
    private String id;
    private String estado;
    private String fecha; 
    private String observaciones;
}