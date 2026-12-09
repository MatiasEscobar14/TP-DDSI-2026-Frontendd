package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos;
import java.time.LocalDateTime;
import java.util.List;
public record RankingDTO(int anio, int mes, LocalDateTime generadoEn, boolean provisional,
                         List<Posicion> posiciones, List<Posicion> primerosTres) {
    public record Posicion(int posicion, Long donanteId, String nombre, long misionesCompletadas) {}
}
