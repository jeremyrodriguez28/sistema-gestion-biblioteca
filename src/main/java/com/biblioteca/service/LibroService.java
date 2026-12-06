package com.biblioteca.service;

import com.biblioteca.model.Libro;
import com.biblioteca.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listarLibros() {
        return libroRepository.findByActivoTrue();
    }

    public List<Libro> buscarLibros(String texto) {

        if (texto == null || texto.isBlank()) {
            return listarLibros();
        }

        return libroRepository
                .findByActivoTrueAndTituloContainingIgnoreCaseOrActivoTrueAndAutorContainingIgnoreCase(
                        texto, texto);
    }

    public Optional<Libro> buscarPorId(Long id) {
        return libroRepository.findById(id);
    }

    public Libro guardarLibro(Libro libro) {

        if (libro.getActivo() == null) {
            libro.setActivo(true);
        }

        return libroRepository.save(libro);
    }

    public Libro actualizarLibro(Long id, Libro libroActualizado) {

        Libro libroExistente = libroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un libro con el identificador: " + id));

        libroExistente.setTitulo(libroActualizado.getTitulo());
        libroExistente.setAutor(libroActualizado.getAutor());
        libroExistente.setCategoria(libroActualizado.getCategoria());
        libroExistente.setAnioPublicacion(libroActualizado.getAnioPublicacion());
        libroExistente.setCantidadDisponible(
                libroActualizado.getCantidadDisponible());

        return libroRepository.save(libroExistente);
    }

    public void desactivarLibro(Long id) {

        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un libro con el identificador: " + id));

        libro.setActivo(false);

        libroRepository.save(libro);
    }

    public List<Libro> listarLibrosDisponibles() {
        return libroRepository
            .findByActivoTrueAndCantidadDisponibleGreaterThan(0);
}
}