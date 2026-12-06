package com.biblioteca.repository;

import com.biblioteca.model.EstadoPrestamo;
import com.biblioteca.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findAllByOrderByFechaPrestamoDesc();

    List<Prestamo> findByEstadoOrderByFechaPrestamoDesc(
            EstadoPrestamo estado);

    List<Prestamo>
    findByUsuarioNombreCompletoContainingIgnoreCaseOrUsuarioNumeroIdentificacionContainingIgnoreCaseOrLibroTituloContainingIgnoreCaseOrLibroAutorContainingIgnoreCaseOrderByFechaPrestamoDesc(
            String nombreCompleto,
            String numeroIdentificacion,
            String titulo,
            String autor);

    List<Prestamo>
    findByEstadoAndUsuarioNombreCompletoContainingIgnoreCaseOrEstadoAndUsuarioNumeroIdentificacionContainingIgnoreCaseOrEstadoAndLibroTituloContainingIgnoreCaseOrEstadoAndLibroAutorContainingIgnoreCaseOrderByFechaPrestamoDesc(
            EstadoPrestamo estadoNombre,
            String nombreCompleto,
            EstadoPrestamo estadoIdentificacion,
            String numeroIdentificacion,
            EstadoPrestamo estadoTitulo,
            String titulo,
            EstadoPrestamo estadoAutor,
            String autor);
}