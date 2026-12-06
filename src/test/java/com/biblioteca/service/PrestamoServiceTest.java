package com.biblioteca.service;

import com.biblioteca.model.EstadoPrestamo;
import com.biblioteca.model.Libro;
import com.biblioteca.model.Prestamo;
import com.biblioteca.model.Usuario;
import com.biblioteca.repository.LibroRepository;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrestamoServiceTest {

    @Mock
    private PrestamoRepository prestamoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private LibroRepository libroRepository;

    @InjectMocks
    private PrestamoService prestamoService;

    private Usuario usuario;
    private Libro libro;

    @BeforeEach
    void configurarDatos() {

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombreCompleto("Usuario de prueba");
        usuario.setNumeroIdentificacion("TEST-001");
        usuario.setCorreo("usuario@test.local");
        usuario.setTelefono("0000-0000");
        usuario.setActivo(true);

        libro = new Libro();
        libro.setId(1L);
        libro.setTitulo("Libro de prueba");
        libro.setAutor("Autor de prueba");
        libro.setCategoria("Pruebas");
        libro.setAnioPublicacion(2020);
        libro.setCantidadDisponible(3);
        libro.setActivo(true);
    }

    @Test
    void registrarPrestamoDebeCrearPrestamoActivoYReducirDisponibilidad() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(libro));

        when(prestamoRepository.save(any(Prestamo.class)))
                .thenAnswer(invocacion ->
                        invocacion.getArgument(0));

        LocalDate fechaPrevista =
                LocalDate.now().plusDays(7);

        Prestamo resultado =
                prestamoService.registrarPrestamo(
                        1L,
                        1L,
                        fechaPrevista);

        assertNotNull(resultado);

        assertEquals(
                EstadoPrestamo.ACTIVO,
                resultado.getEstado());

        assertEquals(
                usuario,
                resultado.getUsuario());

        assertEquals(
                libro,
                resultado.getLibro());

        assertEquals(
                LocalDate.now(),
                resultado.getFechaPrestamo());

        assertEquals(
                fechaPrevista,
                resultado.getFechaPrevistaDevolucion());

        assertNull(resultado.getFechaDevolucion());

        assertEquals(
                2,
                libro.getCantidadDisponible());

        verify(libroRepository)
                .save(libro);

        verify(prestamoRepository)
                .save(any(Prestamo.class));
    }

    @Test
    void registrarPrestamoDebeRechazarLibroSinDisponibilidad() {

        libro.setCantidadDisponible(0);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(libro));

        IllegalArgumentException excepcion =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> prestamoService.registrarPrestamo(
                                1L,
                                1L,
                                LocalDate.now().plusDays(7)));

        assertEquals(
                "El libro seleccionado no tiene unidades disponibles",
                excepcion.getMessage());

        verify(prestamoRepository, never())
                .save(any(Prestamo.class));
    }

    @Test
    void registrarPrestamoDebeRechazarUsuarioInactivo() {

        usuario.setActivo(false);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        IllegalArgumentException excepcion =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> prestamoService.registrarPrestamo(
                                1L,
                                1L,
                                LocalDate.now().plusDays(7)));

        assertEquals(
                "El usuario seleccionado está inactivo",
                excepcion.getMessage());

        verify(libroRepository, never())
                .save(any(Libro.class));

        verify(prestamoRepository, never())
                .save(any(Prestamo.class));
    }

    @Test
    void registrarPrestamoDebeRechazarFechaAnterior() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(libro));

        LocalDate fechaAnterior =
                LocalDate.now().minusDays(1);

        IllegalArgumentException excepcion =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> prestamoService.registrarPrestamo(
                                1L,
                                1L,
                                fechaAnterior));

        assertEquals(
                "La fecha prevista de devolución no puede ser anterior a la fecha del préstamo",
                excepcion.getMessage());

        assertEquals(
                3,
                libro.getCantidadDisponible());

        verify(libroRepository, never())
                .save(any(Libro.class));

        verify(prestamoRepository, never())
                .save(any(Prestamo.class));
    }

    @Test
    void registrarDevolucionDebeMarcarPrestamoDevueltoYAumentarDisponibilidad() {

        libro.setCantidadDisponible(2);

        Prestamo prestamo = new Prestamo();
        prestamo.setId(1L);
        prestamo.setUsuario(usuario);
        prestamo.setLibro(libro);
        prestamo.setFechaPrestamo(
                LocalDate.now().minusDays(5));
        prestamo.setFechaPrevistaDevolucion(
                LocalDate.now().plusDays(2));
        prestamo.setEstado(EstadoPrestamo.ACTIVO);

        when(prestamoRepository.findById(1L))
                .thenReturn(Optional.of(prestamo));

        when(prestamoRepository.save(any(Prestamo.class)))
                .thenAnswer(invocacion ->
                        invocacion.getArgument(0));

        Prestamo resultado =
                prestamoService.registrarDevolucion(1L);

        assertEquals(
                EstadoPrestamo.DEVUELTO,
                resultado.getEstado());

        assertEquals(
                LocalDate.now(),
                resultado.getFechaDevolucion());

        assertEquals(
                3,
                libro.getCantidadDisponible());

        verify(libroRepository)
                .save(libro);

        verify(prestamoRepository)
                .save(prestamo);
    }

    @Test
    void registrarDevolucionDebeRechazarDevolucionDuplicada() {

        libro.setCantidadDisponible(3);

        Prestamo prestamo = new Prestamo();
        prestamo.setId(1L);
        prestamo.setUsuario(usuario);
        prestamo.setLibro(libro);
        prestamo.setFechaPrestamo(
                LocalDate.now().minusDays(10));
        prestamo.setFechaPrevistaDevolucion(
                LocalDate.now().minusDays(3));
        prestamo.setFechaDevolucion(
                LocalDate.now().minusDays(2));
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);

        when(prestamoRepository.findById(1L))
                .thenReturn(Optional.of(prestamo));

        IllegalArgumentException excepcion =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> prestamoService
                                .registrarDevolucion(1L));

        assertEquals(
                "Este préstamo ya fue devuelto",
                excepcion.getMessage());

        assertEquals(
                3,
                libro.getCantidadDisponible());

        verify(libroRepository, never())
                .save(any(Libro.class));

        verify(prestamoRepository, never())
                .save(any(Prestamo.class));
    }
}