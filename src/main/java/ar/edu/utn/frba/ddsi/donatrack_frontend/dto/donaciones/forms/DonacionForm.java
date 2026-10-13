package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.forms;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Formulario de registro de donacion de /admin/donaciones.
 * donante: valor de OpcionDonanteDTO (identifica tipo e id de la persona donante).
 */
@Data
@NoArgsConstructor
public class DonacionForm {
    private String donante;
    private String descripcion;
    private List<BienForm> bienes = new ArrayList<>();
}
