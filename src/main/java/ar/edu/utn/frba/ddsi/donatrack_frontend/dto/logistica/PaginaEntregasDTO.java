package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

import lombok.Data;

import java.util.List;

@Data
public class PaginaEntregasDTO {
    private List<EntregaDTO> content = List.of();
    private int number;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
}