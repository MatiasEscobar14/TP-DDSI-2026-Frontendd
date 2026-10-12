package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistroUsuarioDTO {
    private String nombreDeUsuario;
    private String contrasenia;
    private RolDTO rol;
}
