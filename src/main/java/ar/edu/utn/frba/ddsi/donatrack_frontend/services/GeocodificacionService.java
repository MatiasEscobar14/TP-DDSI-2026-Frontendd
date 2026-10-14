package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.geocodificacion.CoordenadasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.geocodificacion.RespuestaNominatimDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

@Slf4j
@Service
public class GeocodificacionService {

    private static final String LATITUD_PREDETERMINADA = "-34.6037";
    private static final String LONGITUD_PREDETERMINADA = "-58.3816";

    private final WebClient clienteWebGeocodificacion;

    public GeocodificacionService(@Qualifier("geocodificacionWebClient") WebClient clienteWebGeocodificacion) {
        this.clienteWebGeocodificacion = clienteWebGeocodificacion;
    }

    public CoordenadasDTO obtenerCoordenadas(String direccion, String ciudad, String provincia, String pais) {
        String direccionCompleta = construirDireccionCompleta(direccion, ciudad, provincia, pais);

        if (direccionCompleta.isBlank()) {
            return new CoordenadasDTO(LATITUD_PREDETERMINADA, LONGITUD_PREDETERMINADA);
        }

        try {
            List<RespuestaNominatimDTO> respuestas = clienteWebGeocodificacion.get()
                    .uri(constructorUri -> constructorUri.path("/search")
                            .queryParam("q", direccionCompleta)
                            .queryParam("format", "json")
                            .queryParam("limit", 1)
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<RespuestaNominatimDTO>>() {})
                    .timeout(Duration.ofSeconds(3))
                    .block();

            if (respuestas != null && !respuestas.isEmpty()) {
                RespuestaNominatimDTO primerResultado = respuestas.get(0);
                if (primerResultado.latitud() != null && primerResultado.longitud() != null) {
                    return new CoordenadasDTO(primerResultado.latitud(), primerResultado.longitud());
                }
            }
        } catch (Exception excepcion) {
            log.warn("Fallo en la geocodificacion de la direccion {}: {}", direccionCompleta, excepcion.getMessage());
        }

        return new CoordenadasDTO(LATITUD_PREDETERMINADA, LONGITUD_PREDETERMINADA);
    }

    private String construirDireccionCompleta(String direccion, String ciudad, String provincia, String pais) {
        StringBuilder constructorDireccion = new StringBuilder();

        if (direccion != null && !direccion.isBlank()) {
            constructorDireccion.append(direccion.trim());
        }
        if (ciudad != null && !ciudad.isBlank()) {
            if (!constructorDireccion.isEmpty()) {
                constructorDireccion.append(", ");
            }
            constructorDireccion.append(ciudad.trim());
        }
        if (provincia != null && !provincia.isBlank()) {
            if (!constructorDireccion.isEmpty()) {
                constructorDireccion.append(", ");
            }
            constructorDireccion.append(provincia.trim());
        }
        if (pais != null && !pais.isBlank()) {
            if (!constructorDireccion.isEmpty()) {
                constructorDireccion.append(", ");
            }
            constructorDireccion.append(pais.trim());
        }

        return constructorDireccion.toString();
    }
}
