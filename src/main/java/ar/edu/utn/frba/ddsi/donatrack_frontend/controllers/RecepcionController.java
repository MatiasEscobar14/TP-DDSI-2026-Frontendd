package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.RecepcionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Duration;
import java.util.Objects;

@Controller
@RequiredArgsConstructor
public class RecepcionController {

    private final RecepcionService recepcionService;

    @GetMapping("/recepciones/{idDonacion}/fotos/{indice}")
    @ResponseBody
    public ResponseEntity<byte[]> foto(@PathVariable Long idDonacion, @PathVariable int indice,
                                       @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return recepcionService.obtenerFoto(usuario, idDonacion, indice)
                .map(foto -> ResponseEntity.ok()
                        .contentType(Objects.requireNonNullElse(foto.getHeaders().getContentType(), MediaType.APPLICATION_OCTET_STREAM))
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePrivate())
                        .body(foto.getBody()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
