package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EstadoDonacion {
    EN_DEPOSITO("En Depósito"),
    ASIGNACION_REALIZADA("Asignación Realizada"),
    LISTA_PARA_ENTREGAR("Lista para Entregar"),
    EN_TRASLADO("En Traslado"),
    ENTREGADA("Entregada"),
    ENTREGA_FALLIDA("Entrega Fallida"),
    VENCIDA("Vencida");

    private final String etiqueta;
}
