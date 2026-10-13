package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.PersonaJuridicaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.PersonaJuridicaCreateDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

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

    public Map<String, Object> crearPersonaHumana(PersonaHumanaCreateDTO dto) {
        return webClient.post()
                .uri("/personas-humanas")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    public Map<String, Object> crearPersonaJuridica(PersonaJuridicaCreateDTO dto) {
        return webClient.post()
                .uri("/personas-juridicas")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    public Map<String, Object> crearEntidadBeneficiaria(EntidadCreateDTO dto) {
        return webClient.post()
                .uri("/entidades-beneficiarias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
}
