package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistroPersonaJuridicaForm {
    private String razonSocial;
    private String tipoOrganizacion;
    private String rubro;
    private String tipoDocumento;
    private String nroDocumento;
    private String email;
    private String telefono;
    private String whatsapp;
    private String metodoContacto;
    private String representanteNombre;
    private String representanteApellido;
    private String representanteCargo;
    private String representanteTelefono;
    private String password;
    private String confirmarPassword;
    private Boolean terminos;
}
