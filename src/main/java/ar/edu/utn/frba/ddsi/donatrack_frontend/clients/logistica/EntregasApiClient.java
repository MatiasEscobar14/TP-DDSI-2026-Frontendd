package ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.PaginaEntregasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.VolverPendienteDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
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
}
