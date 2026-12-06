package com.biblioteca.repository;

import com.biblioteca.model.CuentaAcceso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import com.biblioteca.model.Rol;

public interface CuentaAccesoRepository
        extends JpaRepository<CuentaAcceso, Long> {

    Optional<CuentaAcceso> findByNombreUsuarioIgnoreCase(
            String nombreUsuario);

    boolean existsByNombreUsuarioIgnoreCase(
            String nombreUsuario);

    long countByRolAndActivoTrue(Rol rol);
}