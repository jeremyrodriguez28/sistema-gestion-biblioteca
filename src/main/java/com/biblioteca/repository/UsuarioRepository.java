package com.biblioteca.repository;

import com.biblioteca.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    List<Usuario> findByActivoTrue();

    List<Usuario>
    findByActivoTrueAndNombreCompletoContainingIgnoreCaseOrActivoTrueAndNumeroIdentificacionContainingIgnoreCase(
            String nombreCompleto,
            String numeroIdentificacion);

    boolean existsByNumeroIdentificacion(String numeroIdentificacion);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByNumeroIdentificacionAndIdNot(
            String numeroIdentificacion,
            Long id);

    boolean existsByCorreoIgnoreCaseAndIdNot(
            String correo,
            Long id);
}