package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;


@Service
public class CamionesApiClient {
    private final WebClient webClient;

    public CamionesApiClient(@Qualifier("logisticaWebClient") WebClient webClient){
        this.webClient = webClient;
    }

    public List<CamionDTO> obtenerCamiones() {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/camiones")
                        .build())
                .retrieve()
                .bodyToFlux(CamionDTO.class)
                .collectList()
                .block(java.time.Duration.ofSeconds(10));
    }

    public CamionDTO crear(ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionFormulario dto) {
        return webClient.post().uri("/camiones").bodyValue(dto).retrieve().bodyToMono(CamionDTO.class).block(java.time.Duration.ofSeconds(10));
    }
    public CamionDTO modificar(String id, ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.CamionFormulario dto) {
        return webClient.put().uri("/camiones/{id}", id).bodyValue(dto).retrieve().bodyToMono(CamionDTO.class).block(java.time.Duration.ofSeconds(10));
    }
    public void eliminar(String id) {
        webClient.delete().uri("/camiones/{id}", id).retrieve().toBodilessEntity().block(java.time.Duration.ofSeconds(10));
    }
    public CamionDTO conductor(String id, String usuario) {
        return webClient.put().uri("/camiones/{id}/conductor", id).bodyValue(java.util.Map.of("usuarioResponsable", usuario))
                .retrieve().bodyToMono(CamionDTO.class).block(java.time.Duration.ofSeconds(10));
    }
    public CamionDTO regreso(String id) {
        return webClient.post().uri("/camiones/{id}/regreso-deposito", id).retrieve().bodyToMono(CamionDTO.class).block(java.time.Duration.ofSeconds(10));
    }
    public void crearCamion(CamionCreateDTO camionDTO) {
        webClient.post()
                .uri("/camiones")
                .bodyValue(camionDTO)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
    public void eliminarCamion(String patente) {
        webClient.delete()
                .uri("/camiones/{id}", patente)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
