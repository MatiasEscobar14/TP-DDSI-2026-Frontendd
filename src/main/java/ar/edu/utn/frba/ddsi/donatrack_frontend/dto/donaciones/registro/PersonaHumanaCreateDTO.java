package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro;

import java.time.LocalDate;
import java.util.List;

public record PersonaHumanaCreateDTO(
    String nombre,
    String apellido,
    LocalDate fechaDeNacimiento,
    String tipoDocumento,
    String nroDocumento,
    String genero,
    List<ContactoDTO> contactos
) {}
