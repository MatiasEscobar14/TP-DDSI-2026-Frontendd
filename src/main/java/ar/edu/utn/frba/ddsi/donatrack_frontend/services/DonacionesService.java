package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.CategoriasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.RecepcionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.RecepcionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.BienDetalleDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.DetalleDonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.EntidadDetalleDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.FotoRecepcionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.PasoHistorialDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.RecepcionDetalleDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class DonacionesService {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("d/M/yyyy");
    // Versión de las fotos de recepción: cambia con cada confirmación nueva de la misma donación
    private static final DateTimeFormatter FORMATO_VERSION_RECEPCION = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    // Donaciones guarda la URL absoluta con su host interno; el navegador pide la foto al front
    private static final String RUTA_IMAGENES_DONACIONES = "/images/";
    private static final String URL_IMAGENES_FRONT = "/donaciones/imagenes/";
    // Los nombres los genera donaciones (UUID + extensión): cualquier otra cosa se rechaza
    private static final Pattern ARCHIVO_IMAGEN = Pattern.compile("[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)?");

    private final DonacionesApiClient donacionesApiClient;
    private final CategoriasApiClient categoriasApiClient;
    private final RecepcionesApiClient recepcionesApiClient;

    public List<DetalleDonacionDTO> buscar(DonacionFiltroDTO filtro) {
        return donacionesApiClient.obtener(filtro).stream()
                .map(donacion -> aDetalle(donacion, false))
                .toList();
    }

    public List<DetalleDonacionDTO> buscarConDonante(DonacionFiltroDTO filtro) {
        return donacionesApiClient.obtener(filtro).stream()
                .map(donacion -> aDetalle(donacion, true))
                .toList();
    }

    public List<DetalleDonacionDTO> buscarConDonanteYRecepcion(DonacionFiltroDTO filtro) {
        return conRecepcion(donacionesApiClient.obtener(filtro), true);
    }

    public List<DetalleDonacionDTO> buscarDelDonante(RolDTO rol, Long donanteId, DonacionFiltroDTO filtro) {
        return conRecepcion(obtenerDelDonante(rol, donanteId, filtro), false);
    }

    public List<DetalleDonacionDTO> buscarDeEntidad(Long entidadId, DonacionFiltroDTO filtro) {
        return conRecepcion(donacionesApiClient.obtenerDeEntidad(entidadId, filtro), false);
    }

    public List<DonacionDTO> obtenerDelDonante(RolDTO rol, Long donanteId, DonacionFiltroDTO filtro) {
        return rol == RolDTO.DONANTE_JURIDICO
                ? donacionesApiClient.obtenerDePersonaJuridica(donanteId, filtro)
                : donacionesApiClient.obtenerDePersonaHumana(donanteId, filtro);
    }

    public List<CategoriaDTO> obtenerCategorias() {
        return categoriasApiClient.obtenerCategorias();
    }


    public List<SubCategoriaDTO> obtenerSubCategorias(Long categoriaId) {
        return categoriasApiClient.obtenerSubCategorias(categoriaId);
    }

    private DetalleDonacionDTO aDetalle(DonacionDTO donacion, boolean conDonante) {
        return aDetalle(donacion, conDonante, null);
    }

    private DetalleDonacionDTO aDetalle(DonacionDTO donacion, boolean conDonante, RecepcionDetalleDTO recepcion) {
        SubCategoriaDTO subCategoria = donacion.subCategoria();
        EstadoDonacion estado = donacion.estado();
        EntidadDetalleDTO entidad = aEntidadDetalle(donacion.entidadAsignada());

        return new DetalleDonacionDTO(
                donacion.id(),
                titulo(donacion),
                donacion.descripcion(),
                subCategoria != null ? subCategoria.categoriaNombre() : null,
                subCategoria != null ? subCategoria.nombre() : null,
                estado != null ? estado.getEtiqueta() : null,
                estado != null ? estado.name().toLowerCase(Locale.ROOT).replace('_', '-') : null,
                formatear(donacion.fechaCreacion()),
                conDonante ? registradoPor(donacion) : null,
                conDonante ? donacion.nombreDonante() : null,
                listaOVacia(donacion.bienes()).stream().map(this::aBienDetalle).toList(),
                listaOVacia(donacion.historialEstados()).stream()
                        .filter(paso -> paso.estadoNuevo() != null)
                        .sorted(Comparator.comparing(HistorialEstadoDonacionDTO::fechaCambio,
                                Comparator.nullsFirst(Comparator.naturalOrder())))
                        .map(this::aPasoHistorial)
                        .toList(),
                entidad,
                estado == EstadoDonacion.ENTREGADA && tieneCoordenadas(entidad),
                recepcion
        );
    }

    private List<DetalleDonacionDTO> conRecepcion(List<DonacionDTO> donaciones, boolean conDonante) {
        Map<Long, RecepcionDTO> recepciones = recepcionesConfirmadas(donaciones);
        return donaciones.stream()
                .map(donacion -> aDetalle(donacion, conDonante, aRecepcion(donacion.id(), recepciones.get(donacion.id()))))
                .toList();
    }

    // Si logística no responde se muestran las donaciones igual, sin la galería de recepción
    private Map<Long, RecepcionDTO> recepcionesConfirmadas(List<DonacionDTO> donaciones) {
        List<Long> entregadas = donaciones.stream()
                .filter(donacion -> donacion.estado() == EstadoDonacion.ENTREGADA && donacion.id() != null)
                .map(DonacionDTO::id)
                .toList();
        if (entregadas.isEmpty()) {
            return Map.of();
        }
        try {
            return listaOVacia(recepcionesApiClient.obtener(entregadas)).stream()
                    .filter(recepcion -> recepcion.idDonacion() != null && !listaOVacia(recepcion.fotos()).isEmpty())
                    .collect(Collectors.toMap(RecepcionDTO::idDonacion, recepcion -> recepcion, (anterior, actual) -> actual));
        } catch (WebClientException ex) {
            log.warn("No se pudieron obtener las recepciones de logística: {}", ex.getMessage());
            return Map.of();
        }
    }

    // Las fotos se piden al front por su posición; RecepcionController las trae de logística
    private RecepcionDetalleDTO aRecepcion(Long idDonacion, RecepcionDTO recepcion) {
        if (recepcion == null) {
            return null;
        }
        List<String> fotos = recepcion.fotos();
        // La URL por posición se repite si la recepción se rehace (p. ej. al repetir la demo): la
        // versión evita que el navegador muestre la foto cacheada de la recepción anterior
        String version = recepcion.fechaEntrega() != null
                ? "?v=" + FORMATO_VERSION_RECEPCION.format(recepcion.fechaEntrega())
                : "";
        List<FotoRecepcionDTO> galeria = IntStream.range(0, fotos.size())
                .mapToObj(indice -> new FotoRecepcionDTO("/recepciones/" + idDonacion + "/fotos/" + indice + version, fotos.get(indice)))
                .toList();
        return new RecepcionDetalleDTO(formatear(recepcion.fechaEntrega()), galeria);
    }

    // El paso de historial sin estado anterior es el alta de la donación
    private String registradoPor(DonacionDTO donacion) {
        return listaOVacia(donacion.historialEstados()).stream()
                .filter(paso -> paso.estadoAnterior() == null)
                .map(HistorialEstadoDonacionDTO::usuarioResponsable)
                .findFirst()
                .orElse(null);
    }

    // Formatea el titulo de las donaciones en caso de que una sola donación se segmente en varias distintas
    private String titulo(DonacionDTO donacion) {
        String subcategoria = donacion.subCategoria() != null ? donacion.subCategoria().nombre() : null;
        String vencimiento = listaOVacia(donacion.bienes()).stream()
                .map(BienDTO::fechaVencimiento)
                .filter(Objects::nonNull)
                .findFirst()
                .map(fecha -> "Vence " + formatear(fecha))
                .orElse(null);

        return Stream.of(donacion.descripcion(), subcategoria, vencimiento)
                .filter(parte -> parte != null && !parte.isBlank())
                .collect(Collectors.joining(" · "));
    }

    private EntidadDetalleDTO aEntidadDetalle(EntidadAsignadaDTO entidad) {
        if (entidad == null) {
            return null;
        }
        String ubicacion = Stream.of(entidad.ciudad(), entidad.provincia())
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining(", "));
        return new EntidadDetalleDTO(entidad.razonSocial(), ubicacion, entidad.latitud(), entidad.longitud());
    }

    private boolean tieneCoordenadas(EntidadDetalleDTO entidad) {
        return entidad != null && entidad.latitud() != null && entidad.longitud() != null;
    }

    private BienDetalleDTO aBienDetalle(BienDTO bien) {
        return new BienDetalleDTO(bien.descripcion(), formatearCantidad(bien), detalleDeBien(bien), urlImagen(bien.fotoUrl()));
    }

    // Vacío si el nombre no es de una foto de donaciones o si donaciones no la tiene
    public Optional<ResponseEntity<byte[]>> obtenerImagen(String archivo) {
        if (archivo == null || !ARCHIVO_IMAGEN.matcher(archivo).matches()) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(donacionesApiClient.obtenerImagen(archivo));
        } catch (WebClientResponseException.NotFound ex) {
            return Optional.empty();
        }
    }

    private String urlImagen(String fotoUrl) {
        if (fotoUrl == null || fotoUrl.isBlank()) {
            return null;
        }
        int inicio = fotoUrl.lastIndexOf(RUTA_IMAGENES_DONACIONES);
        String archivo = inicio >= 0 ? fotoUrl.substring(inicio + RUTA_IMAGENES_DONACIONES.length()) : null;
        return archivo != null && ARCHIVO_IMAGEN.matcher(archivo).matches() ? URL_IMAGENES_FRONT + archivo : null;
    }

    private String formatearCantidad(BienDTO bien) {
        if (bien.cantidad() == null) {
            return null;
        }
        if (bien.unidad() == Unidad.KILOGRAMO) {
            return bien.cantidad() + " kg";
        }
        if (bien.unidad() == Unidad.GRAMO) {
            return bien.cantidad() + " g";
        }
        return bien.cantidad() + (bien.cantidad() == 1 ? " unidad" : " unidades");
    }

    private String detalleDeBien(BienDTO bien) {
        if (bien.fechaVencimiento() != null) {
            return "Vence " + formatear(bien.fechaVencimiento());
        }
        if (bien.estaUsado() == null) {
            return null;
        }
        return bien.estaUsado() ? "Usado" : "Nuevo";
    }

    private PasoHistorialDTO aPasoHistorial(HistorialEstadoDonacionDTO paso) {
        return new PasoHistorialDTO(paso.estadoNuevo().getEtiqueta(), formatear(paso.fechaCambio()), paso.observacion());
    }

    private String formatear(TemporalAccessor fecha) {
        return fecha != null ? FORMATO_FECHA.format(fecha) : null;
    }

    private <T> List<T> listaOVacia(List<T> lista) {
        return Objects.requireNonNullElse(lista, List.of());
    }
    public PaginaDonacionesDTO buscarPagina(DonacionFiltroDTO filtro, int page, int size) {
        PaginaDonacionesDTO pagina = donacionesApiClient.obtenerPaginado(filtro, page, size);
        if (pagina == null) {
            return new PaginaDonacionesDTO(List.of(), page, size, 0L, 0, true, true);
        }
        return pagina;
    }

    // Listado público: incluye las fotos de recepción, que son públicas
    public List<DetalleDonacionDTO> mapearDetalles(PaginaDonacionesDTO pagina) {
        if (pagina == null) {
            return List.of();
        }
        return conRecepcion(listaOVacia(pagina.content()), false);
    }
    public List<DetalleDonacionDTO> mapearDetallesConDonanteYRecepcion(PaginaDonacionesDTO pagina) {
        if (pagina == null) {
            return List.of();
        }
        return conRecepcion(listaOVacia(pagina.content()), true);
    }
}