package com.biblioteca.service;

import com.biblioteca.model.CuentaAcceso;
import com.biblioteca.repository.CuentaAccesoRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AutenticacionService implements UserDetailsService {

    private final CuentaAccesoRepository cuentaAccesoRepository;

    public AutenticacionService(
            CuentaAccesoRepository cuentaAccesoRepository) {

        this.cuentaAccesoRepository = cuentaAccesoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String nombreUsuario)
            throws UsernameNotFoundException {

        CuentaAcceso cuenta = cuentaAccesoRepository
                .findByNombreUsuarioIgnoreCase(nombreUsuario)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario o contraseña incorrectos"));

        return User.builder()
                .username(cuenta.getNombreUsuario())
                .password(cuenta.getContrasena())
                .roles(cuenta.getRol().name())
                .disabled(!Boolean.TRUE.equals(cuenta.getActivo()))
                .build();
    }
}