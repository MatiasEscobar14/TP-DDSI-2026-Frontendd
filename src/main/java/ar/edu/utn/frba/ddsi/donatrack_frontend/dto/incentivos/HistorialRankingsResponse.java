package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos;
import java.time.LocalDateTime;
import java.util.List;
public record HistorialRankingsResponse(List<Resumen> content, int number, int totalPages, boolean first, boolean last) {
    public record Resumen(int anio, int mes, LocalDateTime generadoEn) {}
}
