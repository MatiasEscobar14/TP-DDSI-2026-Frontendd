package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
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
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/donaciones")
                        .queryParamIfPresent("estado", Optional.ofNullable(filtro.estado()))
                        .queryParamIfPresent("desde", Optional.ofNullable(filtro.desde()))
                        .queryParamIfPresent("limite", Optional.ofNullable(filtro.limite()))
                        .queryParamIfPresent("categoriaId", Optional.ofNullable(filtro.categoriaId()))
                        .queryParamIfPresent("subcategoriaId", Optional.ofNullable(filtro.subcategoriaId()))
                        .queryParamIfPresent("texto", Optional.ofNullable(filtro.texto()).filter(texto -> !texto.isBlank()))
                        .build())
                .retrieve()
                .bodyToFlux(DonacionDTO.class)
                .collectList()
                .block();
    }
}
