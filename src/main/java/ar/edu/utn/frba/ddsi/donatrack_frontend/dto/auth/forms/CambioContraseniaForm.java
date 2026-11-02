package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CambioContraseniaForm {
    private String contraseniaActual;
    private String nuevaContrasenia;
    private String confirmarNuevaContrasenia;
}
