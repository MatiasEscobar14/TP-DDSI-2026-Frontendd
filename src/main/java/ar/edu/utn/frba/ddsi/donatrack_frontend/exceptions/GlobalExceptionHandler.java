package ar.edu.utn.frba.ddsi.donatrack_frontend.exceptions;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.error.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final String TITULO_NO_ENCONTRADO = "No encontramos lo que buscabas";

    // Errores del front

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView rutaInexistente() {
        return paginaDeError(HttpStatus.NOT_FOUND, TITULO_NO_ENCONTRADO,
                "La página que buscás no existe.");
    }

    // El back respondió sin contenido para un recurso pedido por id
    @ExceptionHandler(NotFoundException.class)
    public ModelAndView recursoInexistente() {
        return paginaDeError(HttpStatus.NOT_FOUND, TITULO_NO_ENCONTRADO,
                "El recurso solicitado no existe o fue eliminado.");
    }

    // Parámetros de la URL que no se pueden convertir
    @ExceptionHandler(BindException.class)
    public ModelAndView parametrosInvalidos() {
        return paginaDeError(HttpStatus.BAD_REQUEST, "Los filtros tienen valores inválidos",
                "Revisá los filtros elegidos o volvé a cargar la página sin filtros.");
    }

    // Fotos que superan los limites configurados en el .properties
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView archivoDemasiadoGrande() {
        return paginaDeError(HttpStatus.BAD_REQUEST, "Las fotos son demasiado pesadas",
                "Cada imagen puede pesar hasta 5 MB. Volvé atrás y elegí fotos más livianas.");
    }

    // @PreAuthorize rechazado en un controller
    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView accesoDenegado() {
        ModelAndView mav = new ModelAndView("error/403");
        mav.setStatus(HttpStatus.FORBIDDEN);
        return mav;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView errorInesperado(Exception ex) {
        log.error("Error no controlado en el front", ex);
        return paginaDeError(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error",
                "Hubo un problema al procesar tu solicitud. Intentá nuevamente más tarde.");
    }

    // Errores de las llamadas a los servicios de backend

    @ExceptionHandler(WebClientResponseException.NotFound.class)
    public ModelAndView recursoNoEncontrado() {
        return paginaDeError(HttpStatus.NOT_FOUND, TITULO_NO_ENCONTRADO,
                "El recurso solicitado no existe o fue eliminado.");
    }

    @ExceptionHandler(WebClientResponseException.Unauthorized.class)
    public String sesionVencida(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/auth/login?expirada=true";
    }

    @ExceptionHandler(WebClientResponseException.Forbidden.class)
    public ModelAndView accesoDenegadoPorElBackend(WebClientResponseException.Forbidden ex) {
        log.warn("El backend rechazó la operación por permisos: {}", ex.getResponseBodyAsString());
        return accesoDenegado();
    }

    // El back rechazó la solicitud: se muestra su mensaje
    @ExceptionHandler(WebClientResponseException.BadRequest.class)
    public ModelAndView solicitudRechazada(WebClientResponseException.BadRequest ex) {
        log.warn("El backend rechazó la solicitud: {}", ex.getResponseBodyAsString());
        return paginaDeError(HttpStatus.BAD_REQUEST, "No pudimos procesar tu solicitud", mensajeDelBackend(ex));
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

    // Si el cuerpo no tiene el formato esperado se usa un mensaje genérico
    private String mensajeDelBackend(WebClientResponseException ex) {
        try {
            ErrorResponseDTO error = ex.getResponseBodyAs(ErrorResponseDTO.class);
            if (error != null && error.message() != null && !error.message().isBlank()) {
                return error.message();
            }
        } catch (RuntimeException e) {
            log.debug("No se pudo leer el cuerpo de error del backend", e);
        }
        return "La solicitud tiene datos inválidos.";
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
