package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.SubCategoriaDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;

@Component
public class CategoriasApiClient {

    private final WebClient webClient;

    public CategoriasApiClient(@Qualifier("donacionesWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public List<CategoriaDTO> obtenerCategorias() {
        return webClient.get()
                .uri("/categorias")
                .retrieve()
                .bodyToFlux(CategoriaDTO.class)
                .collectList()
                .block();
    }

    public List<SubCategoriaDTO> obtenerSubCategorias(Long categoriaId) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/subcategorias")
                        .queryParamIfPresent("categoriaId", Optional.ofNullable(categoriaId))
                        .build())
                .retrieve()
                .bodyToFlux(SubCategoriaDTO.class)
                .collectList()
                .block();
    }
}