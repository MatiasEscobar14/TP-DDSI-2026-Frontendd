package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.forms;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.Unidad;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class BienForm {
    // Solo se usa para volver a mostrar el formulario: el back recibe la subcategoria
    private Long categoriaId;
    private Long subCategoriaId;
    private String descripcion;
    private Integer cantidad;
    private Unidad unidad;
    private Boolean estaUsado;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVencimiento;
    private MultipartFile foto;
}
