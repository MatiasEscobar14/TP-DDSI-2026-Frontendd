package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaginaDonacionesDTO(
        List<DonacionDTO> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public boolean esPrimeraPagina() {
        return first || number == 0;
    }

    public boolean esUltimaPagina() {
        return last || totalPages == 0 || number >= totalPages - 1;
    }

    public int numeroPaginaVisible() {
        return number + 1;
    }
}