package com.biblioteca.service;

import com.biblioteca.model.Libro;
import com.biblioteca.repository.LibroRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private LibroRepository libroRepository;

    @InjectMocks
    private LibroService libroService;

    private Libro libro;

    @BeforeEach
    void configurarDatos() {

        libro = new Libro();
        libro.setId(1L);
        libro.setTitulo("Libro de prueba");
        libro.setAutor("Autor de prueba");
        libro.setCategoria("Categoría de prueba");
        libro.setAnioPublicacion(2020);
        libro.setCantidadDisponible(3);
        libro.setActivo(true);
    }

    @Test
    void guardarLibroDebeGuardarLibroValido() {

        when(libroRepository.save(libro))
                .thenReturn(libro);

        Libro resultado =
                libroService.guardarLibro(libro);

        assertNotNull(resultado);
        assertEquals("Libro de prueba", resultado.getTitulo());
        assertTrue(resultado.getActivo());

        verify(libroRepository).save(libro);
    }

    @Test
    void listarLibrosDebeRetornarSoloActivos() {

        when(libroRepository.findByActivoTrue())
                .thenReturn(List.of(libro));

        List<Libro> resultado =
                libroService.listarLibros();

        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).getActivo());

        verify(libroRepository).findByActivoTrue();
    }

    @Test
    void actualizarLibroDebeActualizarDatos() {

        Libro actualizado = new Libro();
        actualizado.setTitulo("Título actualizado");
        actualizado.setAutor("Autor actualizado");
        actualizado.setCategoria("Nueva categoría");
        actualizado.setAnioPublicacion(2024);
        actualizado.setCantidadDisponible(8);

        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(libro));

        when(libroRepository.save(libro))
                .thenReturn(libro);

        Libro resultado =
                libroService.actualizarLibro(
                        1L,
                        actualizado);

        assertEquals(
                "Título actualizado",
                resultado.getTitulo());

        assertEquals(
                "Autor actualizado",
                resultado.getAutor());

        assertEquals(
                "Nueva categoría",
                resultado.getCategoria());

        assertEquals(
                2024,
                resultado.getAnioPublicacion());

        assertEquals(
                8,
                resultado.getCantidadDisponible());

        verify(libroRepository).save(libro);
    }

    @Test
    void actualizarLibroInexistenteDebeLanzarExcepcion() {

        when(libroRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException excepcion =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> libroService.actualizarLibro(
                                999L,
                                new Libro()));

        assertEquals(
                "No existe un libro con el identificador: 999",
                excepcion.getMessage());

        verify(libroRepository, never())
                .save(any(Libro.class));
    }

    @Test
    void desactivarLibroDebeCambiarActivoAFalse() {

        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(libro));

        libroService.desactivarLibro(1L);

        assertFalse(libro.getActivo());

        verify(libroRepository).save(libro);
    }

    @Test
    void buscarLibrosDebeUsarTituloOAutor() {

        String criterio = "prueba";

        when(libroRepository
                .findByActivoTrueAndTituloContainingIgnoreCaseOrActivoTrueAndAutorContainingIgnoreCase(
                        criterio,
                        criterio))
                .thenReturn(List.of(libro));

        List<Libro> resultado =
                libroService.buscarLibros(criterio);

        assertEquals(1, resultado.size());
        assertEquals(
                "Libro de prueba",
                resultado.get(0).getTitulo());

        verify(libroRepository)
                .findByActivoTrueAndTituloContainingIgnoreCaseOrActivoTrueAndAutorContainingIgnoreCase(
                        criterio,
                        criterio);
    }
}