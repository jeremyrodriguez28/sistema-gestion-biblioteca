package com.biblioteca.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(basePackages = "com.biblioteca.controller.api")
public class ApiExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>>
    manejarRecursoNoEncontrado(
            RecursoNoEncontradoException ex,
            HttpServletRequest request) {

        Map<String, Object> respuesta =
                crearRespuestaBase(
                        HttpStatus.NOT_FOUND,
                        ex.getMessage(),
                        request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(respuesta);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>>
    manejarReglaNegocio(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        Map<String, Object> respuesta =
                crearRespuestaBase(
                        HttpStatus.BAD_REQUEST,
                        ex.getMessage(),
                        request.getRequestURI());

        return ResponseEntity
                .badRequest()
                .body(respuesta);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>>
    manejarValidacion(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> errores =
                new LinkedHashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errores.putIfAbsent(
                                error.getField(),
                                error.getDefaultMessage()));

        Map<String, Object> respuesta =
                crearRespuestaBase(
                        HttpStatus.BAD_REQUEST,
                        "Los datos enviados no son válidos",
                        request.getRequestURI());

        respuesta.put("errores", errores);

        return ResponseEntity
                .badRequest()
                .body(respuesta);
    }

    private Map<String, Object> crearRespuestaBase(
            HttpStatus estado,
            String mensaje,
            String ruta) {

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put(
                "estado",
                estado.value());

        respuesta.put(
                "error",
                estado.getReasonPhrase());

        respuesta.put(
                "mensaje",
                mensaje);

        respuesta.put(
                "ruta",
                ruta);

        return respuesta;
    }
}