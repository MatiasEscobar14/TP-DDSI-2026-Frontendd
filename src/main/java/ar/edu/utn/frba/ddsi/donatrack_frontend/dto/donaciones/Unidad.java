package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Unidad {
    UNIDAD("Unidades"),
    KILOGRAMO("Kilogramos"),
    GRAMO("Gramos");

    private final String etiqueta;
}
