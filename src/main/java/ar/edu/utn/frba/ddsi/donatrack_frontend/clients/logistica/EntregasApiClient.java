package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class EntregasApiClient {
    private final WebClient webClient;

    public EntregasApiClient(@Qualifier("logisticaWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * Obtiene la lista de entregas registradas en el servicio de logística.
     */
    public PaginaEntregasDTO obtenerEntregas(int page, int size) {
        PaginaEntregasDTO pagina = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/entregas")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build())
                .retrieve()
                .bodyToMono(PaginaEntregasDTO.class)
                .block(java.time.Duration.ofSeconds(10));

        return pagina != null ? pagina : new PaginaEntregasDTO();
    }
    public void asignarCamion(String idEntrega, String idCamion) {
        webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/entregas/{idEntrega}/camion/{idCamion}") // Ajustá la ruta según tu backend
                        .build(idEntrega, idCamion))
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    public ResponseEntity<byte[]> obtenerFoto(String idEntrega, int indice) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/entregas/{id}/fotos/{indice}").build(idEntrega, indice))
                .retrieve()
                .toEntity(byte[].class)
                .block();
    }

    public void confirmarRecepcion(String idEntrega, List<MultipartFile> fotos, String usuarioResponsable) {
        MultipartBodyBuilder partes = new MultipartBodyBuilder();
        fotos.forEach(foto -> partes.part("fotos", foto.getResource())
                .contentType(MediaType.parseMediaType(foto.getContentType())));

        webClient.put()
                .uri(uriBuilder -> uriBuilder
                        .path("/entregas/{id}/confirmar-recepcion")
                        .queryParam("usuarioResponsable", usuarioResponsable)
                        .build(idEntrega))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(partes.build()))
                .retrieve()
                .toBodilessEntity()
                .block();
    }
    public void volverAPendiente(String idEntrega, String observacion, String usuarioResponsable) {
        webClient.put()
                .uri(uriBuilder -> uriBuilder
                        .path("/entregas/{id}/volver-pendiente")
                        .build(idEntrega))
                .bodyValue(new VolverPendienteDTO(observacion, usuarioResponsable))
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    public void marcarNoRecibida(String idEntrega, String observacion, String usuarioResponsable) {
        webClient.put()
                .uri(uriBuilder -> uriBuilder
                        .path("/entregas/{id}/no-recibida")
                        .build(idEntrega))
                .bodyValue(new NoRecibidaDTO(observacion, usuarioResponsable))
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    public List<EntregaFiltroDTO> consultarEntregasGraphQl(String estado, String patenteCamion, String rutaId) {
        String query = """
                query BuscarEntregas($estado: String, $patenteCamion: String, $rutaId: String) {
                  entregas(estado: $estado, patenteCamion: $patenteCamion, rutaId: $rutaId) {
                    id
                    estado
                    rutaId
                    ordenParada
                    patenteCamion
                    conductor
                    pesoKg
                  }
                }
                """;

        Map<String, Object> variables = new HashMap<>();
        if (estado != null && !estado.isBlank()) {
            variables.put("estado", estado.trim());
        }
        if (patenteCamion != null && !patenteCamion.isBlank()) {
            variables.put("patenteCamion", patenteCamion.trim());
        }
        if (rutaId != null && !rutaId.isBlank()) {
            variables.put("rutaId", rutaId.trim());
        }

        Map<String, Object> body = new HashMap<>();
        body.put("query", query);
        body.put("variables", variables);

        GraphQlEntregasResponse respuesta = webClient.post()
                .uri("/graphql") // Ajustá si tu backend GraphQL está en otro path (ej. /logistica-service/graphql)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(GraphQlEntregasResponse.class)
                .block();

        if (respuesta == null || respuesta.data() == null || respuesta.data().entregas() == null) {
            return List.of();
        }
        return respuesta.data().entregas();
    }

    private record GraphQlEntregasResponse(GraphQlEntregasData data) {
    }

    private record GraphQlEntregasData(List<EntregaFiltroDTO> entregas) {
    }
}
