package com.biblioteca.controller.api;

import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.model.Usuario;
import com.biblioteca.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

    private final UsuarioService usuarioService;

    public UsuarioRestController(
            UsuarioService usuarioService) {

        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listarUsuarios() {

        return ResponseEntity.ok(
                usuarioService.listarUsuarios());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarUsuario(
            @PathVariable Long id) {

        Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No existe un usuario con el identificador: "
                                        + id));

        return ResponseEntity.ok(usuario);
    }

    @PostMapping
    public ResponseEntity<Usuario> crearUsuario(
            @Valid @RequestBody Usuario usuario) {

        usuario.setId(null);
        usuario.setActivo(true);

        Usuario guardado =
                usuarioService.guardarUsuario(usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(guardado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody Usuario usuario) {

        try {

            Usuario actualizado =
                    usuarioService.actualizarUsuario(
                            id,
                            usuario);

            return ResponseEntity.ok(actualizado);

        } catch (IllegalArgumentException ex) {

            if (usuarioService.buscarPorId(id).isEmpty()) {

                throw new RecursoNoEncontradoException(
                        "No existe un usuario con el identificador: "
                                + id);
            }

            throw ex;
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @PathVariable Long id) {

        if (usuarioService.buscarPorId(id).isEmpty()) {

            throw new RecursoNoEncontradoException(
                    "No existe un usuario con el identificador: "
                            + id);
        }

        usuarioService.desactivarUsuario(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}