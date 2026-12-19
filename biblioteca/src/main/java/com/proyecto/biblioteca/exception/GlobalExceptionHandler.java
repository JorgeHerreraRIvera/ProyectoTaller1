
package com.proyecto.biblioteca.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // =====================================
    // RECURSO NO ENCONTRADO
    // =====================================

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>>
            handleResourceNotFoundException(
                ResourceNotFoundException ex
            ) {

        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(Map.of(
                "mensaje", ex.getMessage() != null
                    ? ex.getMessage()
                    : "No se encontró el recurso solicitado."
            ));
    }

    // =====================================
    // DATOS INCORRECTOS
    // =====================================

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>>
            handleIllegalArgumentException(
                IllegalArgumentException ex
            ) {

        return ResponseEntity
            .badRequest()
            .body(Map.of(
                "mensaje", ex.getMessage() != null
                    ? ex.getMessage()
                    : "Los datos proporcionados no son válidos."
            ));
    }

    // =====================================
    // OPERACIÓN NO PERMITIDA
    // =====================================

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>>
            handleIllegalStateException(
                IllegalStateException ex
            ) {

        return ResponseEntity
            .badRequest()
            .body(Map.of(
                "mensaje", ex.getMessage() != null
                    ? ex.getMessage()
                    : "No se puede realizar la operación."
            ));
    }
    
    // =====================================
    // FORMATO INCORRECTO DE LOS DATOS
    // =====================================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>>
            handleHttpMessageNotReadableException(
                HttpMessageNotReadableException ex
            ) {

        return ResponseEntity
            .badRequest()
            .body(Map.of(
                "mensaje",
                "Los datos enviados contienen un formato incorrecto. "
                + "Verifique los números y fechas. (mensajeDelBACK)"
            ));
    }

    // =====================================
    // PARÁMETRO INCORRECTO
    // =====================================

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>>
            handleMethodArgumentTypeMismatchException(
                MethodArgumentTypeMismatchException ex
            ) {

        return ResponseEntity
            .badRequest()
            .body(Map.of(
                "mensaje",
                "El valor del parámetro "
                + ex.getName()
                + " no es válido. (mensajeDelBACK)"
            ));
    }
}
