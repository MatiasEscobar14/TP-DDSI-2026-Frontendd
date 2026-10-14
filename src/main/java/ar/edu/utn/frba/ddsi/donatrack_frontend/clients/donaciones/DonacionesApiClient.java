package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.CambioEstadoDonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.RegistroDonacionDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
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

    /**
     * Donaciones ordenadas de la mas reciente a la mas antigua. Los filtros nulos no se envian.
     */
    public List<DonacionDTO> obtener(DonacionFiltroDTO filtro) {
        return buscar("/donaciones", filtro);
    }

    // Solo la propia persona o un ADMIN: el back controla que sea dueña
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
                .uri(uriBuilder -> uriBuilder
                        .path(ruta)
                        .queryParamIfPresent("estado", Optional.ofNullable(filtro.estado()))
                        .queryParamIfPresent("desde", Optional.ofNullable(filtro.desde()))
                        .queryParamIfPresent("limite", Optional.ofNullable(filtro.limite()))
                        .queryParamIfPresent("categoriaId", Optional.ofNullable(filtro.categoriaId()))
                        .queryParamIfPresent("subcategoriaId", Optional.ofNullable(filtro.subcategoriaId()))
                        .queryParamIfPresent("texto", Optional.ofNullable(filtro.texto()).filter(texto -> !texto.isBlank()))
                        .build(variables))
                .retrieve()
                .bodyToFlux(DonacionDTO.class)
                .collectList()
                .block();
    }

    /**
     * Request multipart: la parte "donacion" lleva el JSON y cada bien referencia su foto en "fotos" por indiceFoto.
     */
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
}
