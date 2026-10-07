package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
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
    public List<DonacionDTO> obtener(EstadoDonacion estado, LocalDate desde, Integer limite) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/donaciones")
                        .queryParamIfPresent("estado", Optional.ofNullable(estado))
                        .queryParamIfPresent("desde", Optional.ofNullable(desde))
                        .queryParamIfPresent("limite", Optional.ofNullable(limite))
                        .build())
                .retrieve()
                .bodyToFlux(DonacionDTO.class)
                .collectList()
                .block();
    }
}