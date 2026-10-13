package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistroEntidadForm {
    private String nombreOrganizacion;
    private String pais;
    private String provincia;
    private String ciudad;
    private String codigoPostal;
    private String direccion;
    private String email;
    private String sms;
    private String whatsapp;
    private String tipoOrganizacion;
    private Integer cantidadPersonas;
    private String descripcion;
    private String password;
    private String confirmarPassword;
    private Boolean terminos;
}
