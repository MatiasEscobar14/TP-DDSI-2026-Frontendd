package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.notificaciones;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum TipoNotificacion {
    NUEVA_DONACION,
    EN_TRASLADO,
    ENTREGADA,
    MISION_COMPLETADA;

    // Un valor que no conocemos (ej. el back manda el medio: CORREO, SMS) queda en null en vez de romper la página
    @JsonCreator
    public static TipoNotificacion desde(String valor) {
        return Arrays.stream(values())
                .filter(tipo -> tipo.name().equals(valor))
                .findFirst()
                .orElse(null);
    }
}
