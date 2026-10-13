package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record DonacionFiltroDTO(
        EstadoDonacion estado,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
        Integer limite,
        Long categoriaId,
        Long subcategoriaId,
        String texto
) {}