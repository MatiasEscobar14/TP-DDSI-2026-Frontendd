package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
    private String accessToken;
    private String refreshToken;
    private String tipoToken;
    private Long usuarioId;
    private String nombreDeUsuario;
    private RolDTO rol;
}
