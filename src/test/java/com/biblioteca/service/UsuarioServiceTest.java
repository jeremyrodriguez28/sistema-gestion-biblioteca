package com.biblioteca.service;

import com.biblioteca.model.Usuario;
import com.biblioteca.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuario;

    @BeforeEach
    void configurarDatos() {

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombreCompleto("Usuario de prueba");
        usuario.setNumeroIdentificacion("TEST-001");
        usuario.setCorreo("usuario@test.local");
        usuario.setTelefono("8888-0000");
        usuario.setActivo(true);
    }

    @Test
    void guardarUsuarioDebeRegistrarUsuarioValido() {

        when(usuarioRepository.existsByNumeroIdentificacion("TEST-001"))
                .thenReturn(false);

        when(usuarioRepository.existsByCorreoIgnoreCase("usuario@test.local"))
                .thenReturn(false);

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado =
                usuarioService.guardarUsuario(usuario);

        assertNotNull(resultado);
        assertEquals("Usuario de prueba", resultado.getNombreCompleto());
        assertTrue(resultado.getActivo());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void guardarUsuarioDebeRechazarIdentificacionDuplicada() {

        when(usuarioRepository.existsByNumeroIdentificacion("TEST-001"))
                .thenReturn(true);

        IllegalArgumentException excepcion =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> usuarioService.guardarUsuario(usuario));

        assertEquals(
                "Ya existe un usuario con ese número de identificación",
                excepcion.getMessage());

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    @Test
    void guardarUsuarioDebeRechazarCorreoDuplicado() {

        when(usuarioRepository.existsByNumeroIdentificacion("TEST-001"))
                .thenReturn(false);

        when(usuarioRepository.existsByCorreoIgnoreCase("usuario@test.local"))
                .thenReturn(true);

        IllegalArgumentException excepcion =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> usuarioService.guardarUsuario(usuario));

        assertEquals(
                "Ya existe un usuario con ese correo electrónico",
                excepcion.getMessage());

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    @Test
    void actualizarUsuarioDebeActualizarDatos() {

        Usuario actualizado = new Usuario();
        actualizado.setNombreCompleto("Usuario actualizado");
        actualizado.setNumeroIdentificacion("TEST-002");
        actualizado.setCorreo("actualizado@test.local");
        actualizado.setTelefono("8888-9999");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository
                .existsByNumeroIdentificacionAndIdNot("TEST-002", 1L))
                .thenReturn(false);

        when(usuarioRepository
                .existsByCorreoIgnoreCaseAndIdNot(
                        "actualizado@test.local", 1L))
                .thenReturn(false);

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado =
                usuarioService.actualizarUsuario(
                        1L,
                        actualizado);

        assertEquals(
                "Usuario actualizado",
                resultado.getNombreCompleto());

        assertEquals(
                "TEST-002",
                resultado.getNumeroIdentificacion());

        assertEquals(
                "actualizado@test.local",
                resultado.getCorreo());

        assertEquals(
                "8888-9999",
                resultado.getTelefono());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void desactivarUsuarioDebeCambiarActivoAFalse() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        usuarioService.desactivarUsuario(1L);

        assertFalse(usuario.getActivo());

        verify(usuarioRepository).save(usuario);
    }
}