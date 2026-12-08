package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos;
import java.util.Map;
import java.util.List;
public record MetricasResponse(Integer totalDonacionesHistoricas, Integer donacionesMesActual,
    Integer donacionesMesAnterior, Map<String, Integer> donacionesPorMes, Integer misionesCompletadas,
    Integer diferenciaMensual, Double variacionMensualPorcentual, Integer entregasExitosas,
    Integer organizacionesAsistidas, Integer posicionRankingMensual, String periodoRankingMensual) {
    public List<MesVisual> evolucion() {
        if (donacionesPorMes == null) return List.of();
        int max = donacionesPorMes.values().stream().filter(java.util.Objects::nonNull).mapToInt(Integer::intValue).max().orElse(0);
        return donacionesPorMes.entrySet().stream().sorted(Map.Entry.comparingByKey())
            .map(e -> new MesVisual(e.getKey(), e.getValue(), max <= 0 || e.getValue() == null ? 0 : Math.max(0, 100.0 * e.getValue() / max))).toList();
    }
    public record MesVisual(String periodo, Integer cantidad, double ancho) {}
}
