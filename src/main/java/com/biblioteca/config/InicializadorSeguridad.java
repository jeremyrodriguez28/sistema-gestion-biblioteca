package com.biblioteca.config;

import com.biblioteca.model.Rol;
import com.biblioteca.repository.CuentaAccesoRepository;
import com.biblioteca.service.CuentaAccesoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class InicializadorSeguridad {

    @Bean
    public CommandLineRunner crearAdministradorInicial(
            CuentaAccesoRepository cuentaAccesoRepository,
            CuentaAccesoService cuentaAccesoService) {

        return args -> {

            String usuario = System.getenv(
                    "BIBLIOTECA_ADMIN_USUARIO");

            String contrasena = System.getenv(
                    "BIBLIOTECA_ADMIN_CONTRASENA");

            if (!StringUtils.hasText(usuario)
                    || !StringUtils.hasText(contrasena)) {

                return;
            }

            if (cuentaAccesoRepository
                    .existsByNombreUsuarioIgnoreCase(usuario)) {

                return;
            }

            cuentaAccesoService.crearCuenta(
                    usuario,
                    contrasena,
                    Rol.ADMINISTRADOR);

            System.out.println(
                    "Cuenta administrativa inicial creada correctamente.");
        };
    }
}