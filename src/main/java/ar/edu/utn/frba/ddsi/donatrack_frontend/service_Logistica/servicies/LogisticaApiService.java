package ar.edu.utn.frba.ddsi.donatrack_frontend.service_Logistica.servicies;

import ar.edu.utn.frba.ddsi.donatrack_frontend.service_Logistica.dto.CamionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.service_Logistica.dto.EntregaDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;


@Service
public class LogisticaApiService {
    private final WebClient webClient;
    private final String logisticaServiceUrl;

    public LogisticaApiService(@Value("${service.logistica.url}")String logisticaServiceUrl){
        this.webClient = WebClient.builder().build();
        this.logisticaServiceUrl = logisticaServiceUrl;
    }
    public List<CamionDTO> obtenerCamiones() {
        return webClient.get()
                .uri(logisticaServiceUrl + "/logistica-service/camiones")
                .retrieve()
                .bodyToFlux(CamionDTO.class) // <-- Mapeo directo a CamionDTO
                .collectList()
                .block();
    }
    public CamionDTO obtenerCamionPorId(String id) {
        return webClient.get()
                .uri(logisticaServiceUrl + "/logistica-service/camiones/" + id)
                .retrieve()
                .bodyToMono(CamionDTO.class)
                .block();
    }

    public CamionDTO crearCamion(Object camionCreateDTO) {
        return webClient.post()
                .uri(logisticaServiceUrl + "/logistica-service/camiones")
                .bodyValue(camionCreateDTO)
                .retrieve()
                .bodyToMono(CamionDTO.class)
                .block();
    }

    public void eliminarCamion(String id) {
        webClient.delete()
                .uri(logisticaServiceUrl + "/logistica-service/camiones/" + id)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }
    public List<EntregaDTO> obtenerEntregas() {
        return webClient.get()
                .uri(logisticaServiceUrl + "/logistica-service/entregas")
                .retrieve()
                .bodyToFlux(EntregaDTO.class) // <-- Mapeo directo a EntregaDTO
                .collectList()
                .block();
    }
}
