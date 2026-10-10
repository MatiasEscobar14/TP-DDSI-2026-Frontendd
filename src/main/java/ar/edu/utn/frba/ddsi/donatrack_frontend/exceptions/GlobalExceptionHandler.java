package ar.edu.utn.frba.ddsi.donatrack_frontend.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.ModelAndView;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WebClientResponseException.NotFound.class)
    public ModelAndView recursoNoEncontrado(WebClientResponseException.NotFound ex) {
        return paginaDeError(HttpStatus.NOT_FOUND, "No encontramos lo que buscabas",
                "El recurso solicitado no existe o fue eliminado.");
    }

    @ExceptionHandler(WebClientRequestException.class)
    public ModelAndView servicioNoDisponible(WebClientRequestException ex) {
        log.error("Servicio de backend no disponible: {}", ex.getMessage());
        return paginaDeError(HttpStatus.SERVICE_UNAVAILABLE, "Servicio no disponible",
                "No pudimos comunicarnos con el servidor. Intentá nuevamente en unos minutos.");
    }

    @ExceptionHandler(WebClientException.class)
    public ModelAndView errorDeBackend(WebClientException ex) {
        log.error("Error en la llamada al backend: {}", ex.getMessage());
        return paginaDeError(HttpStatus.BAD_GATEWAY, "Ocurrió un error",
                "Hubo un problema al procesar tu solicitud. Intentá nuevamente más tarde.");
    }

    private ModelAndView paginaDeError(HttpStatus status, String titulo, String mensaje) {
        ModelAndView mav = new ModelAndView("error/servicio");
        mav.setStatus(status);
        mav.addObject("status", status.value());
        mav.addObject("tituloError", titulo);
        mav.addObject("mensajeError", mensaje);
        return mav;
    }
}