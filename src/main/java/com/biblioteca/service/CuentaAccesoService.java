package com.biblioteca.service;

import com.biblioteca.model.CuentaAcceso;
import com.biblioteca.model.Rol;
import com.biblioteca.repository.CuentaAccesoRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CuentaAccesoService {

    private final CuentaAccesoRepository cuentaAccesoRepository;
    private final PasswordEncoder passwordEncoder;

    public CuentaAccesoService(
            CuentaAccesoRepository cuentaAccesoRepository,
            PasswordEncoder passwordEncoder) {

        this.cuentaAccesoRepository = cuentaAccesoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CuentaAcceso crearCuenta(
            String nombreUsuario,
            String contrasena,
            Rol rol) {

        String usuarioNormalizado = nombreUsuario.trim();

        if (usuarioNormalizado.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de usuario es obligatorio");
        }

        if (contrasena == null || contrasena.length() < 8) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres");
        }

        if (rol == null) {
            throw new IllegalArgumentException(
                    "Debe indicar el rol de la cuenta");
        }

        if (cuentaAccesoRepository
                .existsByNombreUsuarioIgnoreCase(usuarioNormalizado)) {

            throw new IllegalArgumentException(
                    "Ya existe una cuenta con ese nombre de usuario");
        }

        CuentaAcceso cuenta = new CuentaAcceso();

        cuenta.setNombreUsuario(usuarioNormalizado);
        cuenta.setContrasena(
                passwordEncoder.encode(contrasena));
        cuenta.setRol(rol);
        cuenta.setActivo(true);

        return cuentaAccesoRepository.save(cuenta);
    }

    public List<CuentaAcceso> listarCuentas() {
    return cuentaAccesoRepository.findAll();
}

@Transactional
public void desactivarCuenta(Long id) {

    CuentaAcceso cuenta = cuentaAccesoRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                    "La cuenta seleccionada no existe"));

    if (!Boolean.TRUE.equals(cuenta.getActivo())) {
        throw new IllegalArgumentException(
                "La cuenta ya se encuentra inactiva");
    }

    if (cuenta.getRol() == Rol.ADMINISTRADOR) {

        long administradoresActivos =
                cuentaAccesoRepository
                        .countByRolAndActivoTrue(
                                Rol.ADMINISTRADOR);

        if (administradoresActivos <= 1) {

            throw new IllegalArgumentException(
                    "No se puede desactivar la última cuenta administradora activa");
        }
    }

    cuenta.setActivo(false);

    cuentaAccesoRepository.save(cuenta);
}

@Transactional
public void activarCuenta(Long id) {

    CuentaAcceso cuenta = cuentaAccesoRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                    "La cuenta seleccionada no existe"));

    cuenta.setActivo(true);

    cuentaAccesoRepository.save(cuenta);
}
}