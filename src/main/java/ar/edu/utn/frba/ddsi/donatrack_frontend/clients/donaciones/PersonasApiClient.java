package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.PersonaJuridicaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.PersonaJuridicaCreateDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
public class PersonasApiClient {

    private final WebClient webClient;

    public PersonasApiClient(@Qualifier("donacionesWebClient") WebClient webClient) {
        this.webClient = webClient;
    }
    public List<PersonaHumanaDTO> obtenerPersonasHumanas() {
        return webClient.get()
                .uri("/personas-humanas")
                .retrieve()
                .bodyToFlux(PersonaHumanaDTO.class)
                .collectList()
                .block();
    }

    public List<PersonaJuridicaDTO> obtenerPersonasJuridicas() {
        return webClient.get()
                .uri("/personas-juridicas")
                .retrieve()
                .bodyToFlux(PersonaJuridicaDTO.class)
                .collectList()
                .block();
    }

    public PersonaHumanaDTO obtenerPersonaHumana(Long id) {
        return webClient.get()
                .uri("/personas-humanas/{id}", id)
                .retrieve()
                .bodyToMono(PersonaHumanaDTO.class)
                .block();
    }

    public PersonaJuridicaDTO obtenerPersonaJuridica(Long id) {
        return webClient.get()
                .uri("/personas-juridicas/{id}", id)
                .retrieve()
                .bodyToMono(PersonaJuridicaDTO.class)
                .block();
    }

    public List<PersonaHumanaDTO> obtenerPersonasHumanasDelUsuario(Long usuarioId, String accessToken) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/personas-humanas").queryParam("usuarioId", usuarioId).build())
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .bodyToFlux(PersonaHumanaDTO.class)
                .collectList()
                .block();
    }

    public List<PersonaJuridicaDTO> obtenerPersonasJuridicasDelUsuario(Long usuarioId, String accessToken) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/personas-juridicas").queryParam("usuarioId", usuarioId).build())
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .bodyToFlux(PersonaJuridicaDTO.class)
                .collectList()
                .block();
    }

    public List<EntidadBeneficiariaDTO> obtenerEntidadesDelUsuario(Long usuarioId, String accessToken) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/entidades-beneficiarias").queryParam("usuarioId", usuarioId).build())
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .bodyToFlux(EntidadBeneficiariaDTO.class)
                .collectList()
                .block();
    }

    public PersonaHumanaDTO crearPersonaHumana(PersonaHumanaCreateDTO dto, String accessToken) {
        return webClient.post()
                .uri("/personas-humanas")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(PersonaHumanaDTO.class)
                .block();
    }

    public PersonaHumanaDTO registrarPersonaHumanaPresencialmente(PersonaHumanaCreateDTO dto) {
        return webClient.post()
                .uri("/personas-humanas/registro-presencial")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(PersonaHumanaDTO.class)
                .block();
    }

    public PersonaJuridicaDTO crearPersonaJuridica(PersonaJuridicaCreateDTO dto, String accessToken) {
        return webClient.post()
                .uri("/personas-juridicas")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(PersonaJuridicaDTO.class)
                .block();
    }

    public PersonaJuridicaDTO registrarPersonaJuridicaPresencialmente(PersonaJuridicaCreateDTO dto) {
        return webClient.post()
                .uri("/personas-juridicas/registro-presencial")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(PersonaJuridicaDTO.class)
                .block();
    }

    public EntidadBeneficiariaDTO crearEntidadBeneficiaria(EntidadCreateDTO dto, String accessToken) {
        return webClient.post()
                .uri("/entidades-beneficiarias")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(EntidadBeneficiariaDTO.class)
                .block();
    }

    public void importarDonantesCsv(MultipartFile archivoCsv) {
        MultipartBodyBuilder constructorCuerpoMultipart = new MultipartBodyBuilder();
        var parteArchivoCsv = constructorCuerpoMultipart.part("archivo", archivoCsv.getResource());
        if (archivoCsv.getContentType() != null && !archivoCsv.getContentType().isBlank()) {
            parteArchivoCsv.contentType(MediaType.parseMediaType(archivoCsv.getContentType()));
        }

        webClient.post()
                .uri("/donantes/importacion")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(constructorCuerpoMultipart.build()))
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
