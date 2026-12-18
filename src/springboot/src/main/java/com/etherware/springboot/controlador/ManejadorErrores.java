package com.etherware.springboot.controlador;

import com.etherware.springboot.dto.Respuestas.Mensaje;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

/** Traduce errores de validación y de negocio a respuestas JSON uniformes. */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Mensaje> validacion(MethodArgumentNotValidException ex) {
        FieldError error = ex.getBindingResult().getFieldError();
        String texto = error != null && error.getDefaultMessage() != null
                ? error.getDefaultMessage() : "Los datos enviados no son válidos.";
        return ResponseEntity.badRequest().body(new Mensaje(texto));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Mensaje> reglaNegocio(IllegalArgumentException ex) {
        String texto = ex.getMessage() == null || ex.getMessage().isBlank()
                ? "Los datos enviados no son válidos." : ex.getMessage();
        return ResponseEntity.badRequest().body(new Mensaje(texto));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Mensaje> cuerpoInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(new Mensaje("Los datos enviados tienen un formato inválido."));
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<Mensaje> parametroInvalido(Exception ex) {
        return ResponseEntity.badRequest()
                .body(new Mensaje("Los parámetros enviados no son válidos."));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Mensaje> estadoHttp(ResponseStatusException ex) {
        String texto = ex.getReason() == null ? "No fue posible completar la solicitud." : ex.getReason();
        return ResponseEntity.status(ex.getStatusCode()).body(new Mensaje(texto));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Mensaje> inesperado(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new Mensaje("Ocurrió un error inesperado al procesar la solicitud."));
    }
}
