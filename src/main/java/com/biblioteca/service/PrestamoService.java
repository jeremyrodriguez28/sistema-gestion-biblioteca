package com.biblioteca.service;

import com.biblioteca.model.EstadoPrestamo;
import com.biblioteca.model.Libro;
import com.biblioteca.model.Prestamo;
import com.biblioteca.model.Usuario;
import com.biblioteca.repository.LibroRepository;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LibroRepository libroRepository;

    public PrestamoService(
            PrestamoRepository prestamoRepository,
            UsuarioRepository usuarioRepository,
            LibroRepository libroRepository) {

        this.prestamoRepository = prestamoRepository;
        this.usuarioRepository = usuarioRepository;
        this.libroRepository = libroRepository;
    }

    public List<Prestamo> listarPrestamos() {
        return prestamoRepository
                .findAllByOrderByFechaPrestamoDesc();
    }

    public List<Prestamo> listarPrestamosActivos() {
        return prestamoRepository
                .findByEstadoOrderByFechaPrestamoDesc(
                        EstadoPrestamo.ACTIVO);
    }

    @Transactional
    public Prestamo registrarPrestamo(
            Long usuarioId,
            Long libroId,
            LocalDate fechaPrevistaDevolucion) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario seleccionado no existe"));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                    "El usuario seleccionado está inactivo");
        }

        Libro libro = libroRepository.findById(libroId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El libro seleccionado no existe"));

        if (!Boolean.TRUE.equals(libro.getActivo())) {
            throw new IllegalArgumentException(
                    "El libro seleccionado está inactivo");
        }

        if (libro.getCantidadDisponible() == null
                || libro.getCantidadDisponible() <= 0) {

            throw new IllegalArgumentException(
                    "El libro seleccionado no tiene unidades disponibles");
        }

        LocalDate fechaPrestamo = LocalDate.now();

        if (fechaPrevistaDevolucion == null) {
            throw new IllegalArgumentException(
                    "Debe indicar la fecha prevista de devolución");
        }

        if (fechaPrevistaDevolucion.isBefore(fechaPrestamo)) {
            throw new IllegalArgumentException(
                    "La fecha prevista de devolución no puede ser anterior a la fecha del préstamo");
        }

        Prestamo prestamo = new Prestamo();

        prestamo.setUsuario(usuario);
        prestamo.setLibro(libro);
        prestamo.setFechaPrestamo(fechaPrestamo);
        prestamo.setFechaPrevistaDevolucion(
                fechaPrevistaDevolucion);
        prestamo.setEstado(EstadoPrestamo.ACTIVO);

        libro.setCantidadDisponible(
                libro.getCantidadDisponible() - 1);

        libroRepository.save(libro);

        return prestamoRepository.save(prestamo);
    }

    @Transactional
    public Prestamo registrarDevolucion(Long prestamoId) {

        Prestamo prestamo = prestamoRepository.findById(prestamoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El préstamo seleccionado no existe"));

        if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) {
            throw new IllegalArgumentException(
                    "Este préstamo ya fue devuelto");
        }

        Libro libro = prestamo.getLibro();

        prestamo.setFechaDevolucion(LocalDate.now());
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);

        libro.setCantidadDisponible(
                libro.getCantidadDisponible() + 1);

        libroRepository.save(libro);

        return prestamoRepository.save(prestamo);
    }

    public List<Prestamo> buscarHistorial(
        String texto,
        EstadoPrestamo estado) {

    if (texto == null || texto.isBlank()) {

        if (estado == null) {
            return listarPrestamos();
        }

        return prestamoRepository
                .findByEstadoOrderByFechaPrestamoDesc(estado);
    }

    String criterio = texto.trim();

    if (estado == null) {

        return prestamoRepository
                .findByUsuarioNombreCompletoContainingIgnoreCaseOrUsuarioNumeroIdentificacionContainingIgnoreCaseOrLibroTituloContainingIgnoreCaseOrLibroAutorContainingIgnoreCaseOrderByFechaPrestamoDesc(
                        criterio,
                        criterio,
                        criterio,
                        criterio);
    }

    return prestamoRepository
            .findByEstadoAndUsuarioNombreCompletoContainingIgnoreCaseOrEstadoAndUsuarioNumeroIdentificacionContainingIgnoreCaseOrEstadoAndLibroTituloContainingIgnoreCaseOrEstadoAndLibroAutorContainingIgnoreCaseOrderByFechaPrestamoDesc(
                    estado,
                    criterio,
                    estado,
                    criterio,
                    estado,
                    criterio,
                    estado,
                    criterio);
}
}