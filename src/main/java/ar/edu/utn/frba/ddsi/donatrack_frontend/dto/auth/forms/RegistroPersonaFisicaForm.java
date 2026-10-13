package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.forms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistroPersonaFisicaForm {
    private String nombre;
    private String apellido;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaNacimiento;
    private Integer edad;
    private String tipoDocumento;
    private String dni;
    private String genero;
    private String direccion;
    private String email;
    private String telefono;
    private String whatsapp;
    private String metodoContacto;
    private String password;
    private String confirmarPassword;
    private Boolean terminos;
}
