package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.EstadisticasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.ActividadMensualDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadisticasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.BarraMensualDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Datos del encabezado compartido de las vistas admin (fragments/admin-encabezado):
 * métricas y gráfico de actividad mensual.
 */
@Service
@RequiredArgsConstructor
public class AdminEncabezadoService {

    private static final int MESES_GRAFICO = 6;
    private static final Locale ES_AR = Locale.forLanguageTag("es-AR");

    private final EstadisticasApiClient estadisticasApiClient;
    private final LogisticaService logisticaService;

    public EstadisticasDTO obtenerEstadisticas() {
        return estadisticasApiClient.obtenerEstadisticas();
    }

    public long obtenerCamionesActivos() {
        return logisticaService.obtenerCamiones().stream()
                .filter(c -> Boolean.FALSE.equals(c.getEstaEnDeposito()))
                .count();
    }

    public List<BarraMensualDTO> obtenerActividadMensual() {
        List<ActividadMensualDTO> actividad = estadisticasApiClient.obtenerActividadMensual(MESES_GRAFICO);
        long maximo = actividad.stream()
                .mapToLong(mes -> Math.max(mes.donaciones(), mes.entregadas()))
                .max()
                .orElse(0);

        return actividad.stream()
                .map(mes -> {
                    String nombre = nombreDelMes(mes.mes());
                    return new BarraMensualDTO(nombre, nombre + " " + mes.anio(),
                            mes.donaciones(), mes.entregadas(),
                            alto(mes.donaciones(), maximo), alto(mes.entregadas(), maximo));
                })
                .toList();
    }

    private String nombreDelMes(int mes) {
        String nombre = Month.of(mes).getDisplayName(TextStyle.FULL_STANDALONE, ES_AR);
        return nombre.substring(0, 1).toUpperCase(ES_AR) + nombre.substring(1);
    }

    // Un valor distinto de 0 siempre deja una barra visible
    private int alto(long valor, long maximo) {
        if (valor == 0 || maximo == 0) {
            return 0;
        }
        return (int) Math.max(2, Math.round(valor * 100.0 / maximo));
    }
}
