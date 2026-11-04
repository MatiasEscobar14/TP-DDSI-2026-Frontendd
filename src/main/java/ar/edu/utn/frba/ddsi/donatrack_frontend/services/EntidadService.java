package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.EntidadesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.NecesidadesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EntidadDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.SubCategoriaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.forms.NecesidadForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.EncabezadoEntidadDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.NecesidadDetalleDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class EntidadService {

    private static final DonacionFiltroDTO SIN_FILTROS = new DonacionFiltroDTO(null, null, null, null, null, null);

    private final EntidadesApiClient entidadesApiClient;
    private final DonacionesApiClient donacionesApiClient;
    private final NecesidadesApiClient necesidadesApiClient;

    public EncabezadoEntidadDTO obtenerEncabezado(Long entidadId) {
        EntidadDTO entidad = entidadesApiClient.obtenerEntidad(entidadId);
        List<DonacionDTO> donaciones = donacionesApiClient.obtenerDeEntidad(entidadId, SIN_FILTROS);
        return new EncabezadoEntidadDTO(
                entidad.razonSocial(),
                donaciones.size(),
                contarEnEstado(donaciones, EstadoDonacion.ENTREGADA),
                contarEnEstado(donaciones, EstadoDonacion.EN_TRASLADO),
                Objects.requireNonNullElse(entidad.necesidadesPendientes(), 0));
    }

    // Primero las pendientes y, dentro de cada grupo, las más recientes
    public List<NecesidadDetalleDTO> obtenerNecesidades(Long entidadId) {
        return necesidadesApiClient.obtenerDeEntidad(entidadId).stream()
                .sorted(Comparator.comparing((NecesidadDTO necesidad) -> Boolean.TRUE.equals(necesidad.completada()))
                        .thenComparing(NecesidadDTO::id, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::aDetalle)
                .toList();
    }

    // La frecuencia solo aplica a las recurrentes: en las extraordinarias el back la rechaza
    public void registrarNecesidad(Long entidadId, NecesidadForm form) {
        Integer frecuencia = form.getTipoNecesidad() == TipoNecesidad.RECURRENTE ? form.getFrecuenciaEnDias() : null;
        String descripcion = form.getDescripcion() != null ? form.getDescripcion().trim() : null;
        necesidadesApiClient.crear(entidadId, new NecesidadCreateDTO(
                form.getSubCategoriaId(), frecuencia, descripcion, form.getTipoNecesidad(), form.getCantidadRequerida()));
    }

    private long contarEnEstado(List<DonacionDTO> donaciones, EstadoDonacion estado) {
        return donaciones.stream().filter(donacion -> donacion.estado() == estado).count();
    }

    private NecesidadDetalleDTO aDetalle(NecesidadDTO necesidad) {
        SubCategoriaDTO subCategoria = necesidad.subCategoria();
        boolean recurrente = necesidad.tipoNecesidad() == TipoNecesidad.RECURRENTE;
        return new NecesidadDetalleDTO(
                necesidad.descripcion(),
                subCategoria != null ? subCategoria.categoriaNombre() : null,
                subCategoria != null ? subCategoria.nombre() : null,
                recurrente ? "Recurrente" : "Extraordinaria",
                recurrente ? "recurrente" : "extraordinaria",
                recurrente ? frecuencia(necesidad.frecuenciaEnDias()) : null,
                cantidad(necesidad.cantidadRequerida()),
                progreso(necesidad.cantidadSatisfecha(), necesidad.cantidadRequerida()),
                Boolean.TRUE.equals(necesidad.completada()));
    }

    private String progreso(Integer cantidadSatisfecha, Integer cantidadRequerida) {
        if (cantidadSatisfecha == null || cantidadRequerida == null) {
            return null;
        }
        return cantidadSatisfecha + " / " + cantidadRequerida;
    }

    private String frecuencia(Integer dias) {
        if (dias == null) {
            return null;
        }
        return dias == 1 ? "Todos los días" : "Cada " + dias + " días";
    }

    private String cantidad(Integer cantidad) {
        if (cantidad == null) {
            return null;
        }
        return cantidad + (cantidad == 1 ? " unidad" : " unidades");
    }
}
