package com.biblioteca.controller.api;

import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.model.Libro;
import com.biblioteca.service.LibroService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroRestController {

    private final LibroService libroService;

    public LibroRestController(
            LibroService libroService) {

        this.libroService = libroService;
    }

    @GetMapping
    public ResponseEntity<List<Libro>> listarLibros() {

        return ResponseEntity.ok(
                libroService.listarLibros());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Libro> buscarPorId(
            @PathVariable Long id) {

        Libro libro = libroService.buscarPorId(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No existe un libro con el identificador: "
                                        + id));

        return ResponseEntity.ok(libro);
    }

    @PostMapping
    public ResponseEntity<Libro> crearLibro(
            @Valid @RequestBody Libro libro) {

        libro.setId(null);
        libro.setActivo(true);

        Libro guardado =
                libroService.guardarLibro(libro);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Libro> actualizarLibro(
            @PathVariable Long id,
            @Valid @RequestBody Libro libro) {

        try {

            Libro actualizado =
                    libroService.actualizarLibro(
                            id,
                            libro);

            return ResponseEntity.ok(actualizado);

        } catch (IllegalArgumentException ex) {

            throw new RecursoNoEncontradoException(
                    ex.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarLibro(
            @PathVariable Long id) {

        try {

            libroService.desactivarLibro(id);

        } catch (IllegalArgumentException ex) {

            throw new RecursoNoEncontradoException(
                    ex.getMessage());
        }

        return ResponseEntity
                .noContent()
                .build();
    }
}