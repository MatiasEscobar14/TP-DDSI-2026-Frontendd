package ar.edu.utn.frba.ddsi.donatrack_frontend.security;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioAutenticado implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long usuarioId;
    private String username;
    private String accessToken;
    private String refreshToken;
    private RolDTO rol;
    private List<String> permisos;
    private Long donanteId;
    private Long entidadId;
}
