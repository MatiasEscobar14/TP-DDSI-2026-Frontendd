package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos;
import java.time.LocalDateTime;
public record MisionResponse(Long misionId, String nombre, EstadoMision estado, Integer progresoActual,
    LocalDateTime fechaInicio, LocalDateTime fechaCompletada, Integer objetivo, Integer progresoRestante,
    boolean misionActual, boolean bloqueada, String categoriaVigente, String categoriaMision, InsigniaResponse insignia) {
    // Sólo escala visual: el avance y el objetivo siempre provienen del backend.
    public int porcentajeVisual() {
        return objetivo == null || objetivo <= 0 || progresoActual == null ? 0
            : (int) Math.max(0, Math.min(100, 100L * progresoActual / objetivo));
    }
}
