package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.EntidadesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.NecesidadesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.EntregasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EntidadDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.SubCategoriaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.forms.NecesidadForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.PaginaEntregasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.EncabezadoEntidadDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.NecesidadDetalleDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.exceptions.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EntidadService {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DonacionFiltroDTO SIN_FILTROS = new DonacionFiltroDTO(null, null, null, null, null, null);
    private static final DonacionFiltroDTO EN_TRASLADO = new DonacionFiltroDTO(EstadoDonacion.EN_TRASLADO, null, null, null, null, null);
    private static final String ENTREGA_EN_TRASLADO = "EN_TRASLADO";
    // Tope del pedido en logística (max-request-size) y en el client_max_body_size de Nginx
    private static final long MAX_BYTES_FOTOS_RECEPCION = 10L * 1024 * 1024;
    private static final int TAMANO_PAGINA_BUSQUEDA_ENTREGA = 100;
    private final EntidadesApiClient entidadesApiClient;
    private final DonacionesApiClient donacionesApiClient;
    private final NecesidadesApiClient necesidadesApiClient;
    private final EntregasApiClient entregasApiClient;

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

    public void confirmarRecepcion(Long entidadId, Long idDonacion, List<MultipartFile> fotos, String usuarioResponsable) {
        List<MultipartFile> fotosCargadas = Objects.requireNonNullElse(fotos, List.<MultipartFile>of()).stream()
                .filter(foto -> foto != null && !foto.isEmpty())
                .toList();
        if (fotosCargadas.isEmpty()) {
            throw new ValidationException("Subí al menos una foto de los bienes recibidos.");
        }
        if (fotosCargadas.stream().anyMatch(foto -> foto.getContentType() == null || !foto.getContentType().startsWith("image/"))) {
            throw new ValidationException("Las fotos tienen que ser imágenes.");
        }
        if (fotosCargadas.stream().mapToLong(MultipartFile::getSize).sum() > MAX_BYTES_FOTOS_RECEPCION) {
            throw new ValidationException("Entre todas las fotos pueden pesar hasta 10 MB.");
        }

        boolean enTrasladoParaLaEntidad = donacionesApiClient.obtenerDeEntidad(entidadId, EN_TRASLADO).stream()
                .anyMatch(donacion -> idDonacion.equals(donacion.id()));
        if (!enTrasladoParaLaEntidad) {
            throw new ValidationException("Solo se puede confirmar la recepción de una donación tuya que esté en traslado.");
        }

        EntregaDTO entrega = buscarEntregaEnTraslado(idDonacion)
                .orElseThrow(() -> new ValidationException("No encontramos la entrega en traslado de esta donación."));
        entregasApiClient.confirmarRecepcion(entrega.getId(), fotosCargadas, usuarioResponsable);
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
                porcentajeCobertura(necesidad.cantidadSatisfecha(), necesidad.cantidadRequerida()),
                faltante(necesidad.cantidadSatisfecha(), necesidad.cantidadRequerida()),
                recurrente ? periodo(necesidad.fechaInicioPeriodo(), necesidad.frecuenciaEnDias()) : null,
                Boolean.TRUE.equals(necesidad.completada()));
    }

    // Se limita a 100: la cantidad recibida puede superar a la solicitada
    private Integer porcentajeCobertura(Integer cantidadSatisfecha, Integer cantidadRequerida) {
        if (cantidadSatisfecha == null || cantidadRequerida == null || cantidadRequerida <= 0) {
            return null;
        }
        return Math.min(100, cantidadSatisfecha * 100 / cantidadRequerida);
    }

    private String faltante(Integer cantidadSatisfecha, Integer cantidadRequerida) {
        if (cantidadSatisfecha == null || cantidadRequerida == null || cantidadSatisfecha >= cantidadRequerida) {
            return null;
        }
        int restante = cantidadRequerida - cantidadSatisfecha;
        return (restante == 1 ? "Falta " : "Faltan ") + cantidad(restante);
    }

    // El período vence a los frecuenciaEnDias días de su inicio; al vencer, el back lo renueva solo
    private String periodo(LocalDate inicio, Integer frecuenciaEnDias) {
        if (inicio == null || frecuenciaEnDias == null) {
            return null;
        }
        LocalDate renovacion = inicio.plusDays(frecuenciaEnDias);
        if (!LocalDate.now().isBefore(renovacion)) {
            return "Período del " + FORMATO_FECHA.format(inicio) + " vencido · pendiente de renovación automática";
        }
        return "Período vigente del " + FORMATO_FECHA.format(inicio) + " al " + FORMATO_FECHA.format(renovacion.minusDays(1))
                + " · se renueva el " + FORMATO_FECHA.format(renovacion);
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
    private Optional<EntregaDTO> buscarEntregaEnTraslado(Long idDonacion) {
        int paginaActual = 0;
        while (true) {
            PaginaEntregasDTO pagina = entregasApiClient.obtenerEntregas(paginaActual, TAMANO_PAGINA_BUSQUEDA_ENTREGA);
            if (pagina == null || pagina.getContent() == null || pagina.getContent().isEmpty()) {
                return Optional.empty();
            }

            Optional<EntregaDTO> encontrada = pagina.getContent().stream()
                    .filter(e -> idDonacion.equals(e.getIdDonacion()) && ENTREGA_EN_TRASLADO.equals(e.getEstado()))
                    .findFirst();

            if (encontrada.isPresent() || pagina.isLast()) {
                return encontrada;
            }
            paginaActual++;
        }
    }
}
