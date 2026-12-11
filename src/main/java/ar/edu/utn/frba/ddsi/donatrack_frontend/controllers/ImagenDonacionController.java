package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.services.DonacionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Duration;
import java.util.Objects;

// Fotos de los bienes: el navegador no llega a donaciones-service, así que el front las trae
@Controller
@RequiredArgsConstructor
public class ImagenDonacionController {

    private final DonacionesService donacionesService;

    // El nombre es un UUID que no se reutiliza: la foto nunca cambia y se puede cachear
    @GetMapping("/donaciones/imagenes/{archivo:.+}")
    @ResponseBody
    public ResponseEntity<byte[]> imagen(@PathVariable String archivo) {
        return donacionesService.obtenerImagen(archivo)
                .map(foto -> ResponseEntity.ok()
                        .contentType(Objects.requireNonNullElse(foto.getHeaders().getContentType(), MediaType.APPLICATION_OCTET_STREAM))
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                        .body(foto.getBody()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
