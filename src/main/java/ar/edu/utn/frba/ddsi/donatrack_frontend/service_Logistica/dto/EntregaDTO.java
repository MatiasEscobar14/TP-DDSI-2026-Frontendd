package ar.edu.utn.frba.ddsi.donatrack_frontend.service_Logistica.dto;

import lombok.Data;

import java.util.List;

@Data
public class EntregaDTO {
    private String id;
    private String idEntrega; 
    private String idCamion;
    private String estado;
    private String descripcionDonacion;
    private List<HistorialEstadoEntregaDTO> historialEstados;
}