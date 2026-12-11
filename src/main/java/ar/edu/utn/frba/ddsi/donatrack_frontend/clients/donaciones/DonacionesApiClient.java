package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;
@Component
public class DonacionesApiClient {

    private final WebClient webClient;

    public DonacionesApiClient(@Qualifier("donacionesWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public List<DonacionDTO> obtener(DonacionFiltroDTO filtro) {
        int limite = filtro != null && filtro.limite() != null ? filtro.limite() : Integer.MAX_VALUE;
        if (limite <= 0) throw new IllegalArgumentException("El límite debe ser mayor a 0");
        // Mantener el tamaño entre páginas: cambiarlo alteraría el desplazamiento del backend.
        int tamanio = Math.min(100, limite);
        var resultado = new java.util.ArrayList<DonacionDTO>();
        for (int numero = 0; resultado.size() < limite; numero++) {
            PaginaDonacionesDTO pagina = obtenerPaginado(filtro, numero, tamanio);
            if (pagina == null || pagina.content() == null || pagina.number() != numero) {
                throw new IllegalStateException("Respuesta paginada de donaciones inválida");
            }
            int cantidad = Math.min(pagina.content().size(), limite - resultado.size());
            resultado.addAll(pagina.content().subList(0, cantidad));
            if (pagina.esUltimaPagina() || pagina.content().isEmpty()) break;
        }
        return resultado;
    }

    public PaginaDonacionesDTO obtenerPaginado(DonacionFiltroDTO filtro, int page, int size) {
        return buscarPaginado("/donaciones", filtro, page, size);
    }

    public List<DonacionDTO> obtenerDePersonaHumana(Long idPersona, DonacionFiltroDTO filtro) {
        return buscar("/personas-humanas/{id}/donaciones", filtro, idPersona);
    }

    public List<DonacionDTO> obtenerDePersonaJuridica(Long idPersona, DonacionFiltroDTO filtro) {
        return buscar("/personas-juridicas/{id}/donaciones", filtro, idPersona);
    }

    public List<DonacionDTO> obtenerDeEntidad(Long idEntidad, DonacionFiltroDTO filtro) {
        return buscar("/entidades-beneficiarias/{id}/donaciones", filtro, idEntidad);
    }

    private List<DonacionDTO> buscar(String ruta, DonacionFiltroDTO filtro, Object... variables) {
        return webClient.get()
                .uri(uriBuilder -> aplicarFiltros(uriBuilder.path(ruta), filtro).build(variables))
                .retrieve()
                .bodyToFlux(DonacionDTO.class)
                .collectList()
                .block();
    }

    private PaginaDonacionesDTO buscarPaginado(String ruta, DonacionFiltroDTO filtro, int page, int size, Object... variables) {
        return webClient.get()
                .uri(uriBuilder -> aplicarFiltros(uriBuilder.path(ruta), filtro)
                        .queryParam("page", Math.max(0, page))
                        .queryParam("size", Math.max(1, size))
                        .build(variables))
                .retrieve()
                .bodyToMono(PaginaDonacionesDTO.class)
                .block();
    }

    private org.springframework.web.util.UriBuilder aplicarFiltros(
            org.springframework.web.util.UriBuilder builder, DonacionFiltroDTO filtro) {
        if (filtro == null) {
            return builder;
        }
        return builder
                .queryParamIfPresent("estado", Optional.ofNullable(filtro.estado()))
                .queryParamIfPresent("desde", Optional.ofNullable(filtro.desde()))
                .queryParamIfPresent("limite", Optional.ofNullable(filtro.limite()))
                .queryParamIfPresent("categoriaId", Optional.ofNullable(filtro.categoriaId()))
                .queryParamIfPresent("subcategoriaId", Optional.ofNullable(filtro.subcategoriaId()))
                .queryParamIfPresent("texto", Optional.ofNullable(filtro.texto()).filter(texto -> !texto.isBlank()));
    }

    public RegistroDonacionDTO crear(DonacionCreateDTO donacion, List<MultipartFile> fotos) {
        MultipartBodyBuilder partes = new MultipartBodyBuilder();
        partes.part("donacion", donacion, MediaType.APPLICATION_JSON);
        fotos.forEach(foto -> partes.part("fotos", foto.getResource())
                .contentType(MediaType.parseMediaType(foto.getContentType())));

        return webClient.post()
                .uri("/donaciones")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(partes.build()))
                .retrieve()
                .bodyToMono(RegistroDonacionDTO.class)
                .block();
    }

    public void cambiarEstado(Long id, CambioEstadoDonacionDTO cambio) {
        webClient.patch()
                .uri("/donaciones/{id}/estado", id)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(cambio)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    // Foto de un bien, pedida a donaciones por la red interna (el navegador no llega a ese servicio)
    public ResponseEntity<byte[]> obtenerImagen(String archivo) {
        return webClient.get()
                .uri("/images/{archivo}", archivo)
                .retrieve()
                .toEntity(byte[].class)
                .block();
    }
}
