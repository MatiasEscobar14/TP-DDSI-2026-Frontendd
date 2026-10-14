package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.geocodificacion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RespuestaNominatimDTO(
    @JsonProperty("lat") String latitud,
    @JsonProperty("lon") String longitud
) {}
