package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos;
import java.time.LocalDateTime;
import java.util.List;
public record DonanteIncentivosResponse(Long id, String categoriaVigente, ProgresoCategoria progresoCategoria) {
    public record ProgresoCategoria(String nombreCategoria, LocalDateTime fechaDeNivelMaximo,
                                     List<MisionRequerida> misionesNecesarias) {}
    public record MisionRequerida(Long id, String nombre) {}
}
