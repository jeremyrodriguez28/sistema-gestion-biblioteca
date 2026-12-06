package com.biblioteca.service;

import com.biblioteca.model.Usuario;
import com.biblioteca.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findByActivoTrue();
    }

    public List<Usuario> buscarUsuarios(String texto) {

        if (texto == null || texto.isBlank()) {
            return listarUsuarios();
        }

        return usuarioRepository
                .findByActivoTrueAndNombreCompletoContainingIgnoreCaseOrActivoTrueAndNumeroIdentificacionContainingIgnoreCase(
                        texto,
                        texto);
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Usuario guardarUsuario(Usuario usuario) {

        if (usuarioRepository.existsByNumeroIdentificacion(
                usuario.getNumeroIdentificacion())) {

            throw new IllegalArgumentException(
                    "Ya existe un usuario con ese número de identificación");
        }

        if (usuarioRepository.existsByCorreoIgnoreCase(
                usuario.getCorreo())) {

            throw new IllegalArgumentException(
                    "Ya existe un usuario con ese correo electrónico");
        }

        if (usuario.getActivo() == null) {
            usuario.setActivo(true);
        }

        return usuarioRepository.save(usuario);
    }

    public Usuario actualizarUsuario(
            Long id,
            Usuario usuarioActualizado) {

        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un usuario con el identificador: " + id));

        if (usuarioRepository.existsByNumeroIdentificacionAndIdNot(
                usuarioActualizado.getNumeroIdentificacion(),
                id)) {

            throw new IllegalArgumentException(
                    "Ya existe otro usuario con ese número de identificación");
        }

        if (usuarioRepository.existsByCorreoIgnoreCaseAndIdNot(
                usuarioActualizado.getCorreo(),
                id)) {

            throw new IllegalArgumentException(
                    "Ya existe otro usuario con ese correo electrónico");
        }

        usuarioExistente.setNombreCompleto(
                usuarioActualizado.getNombreCompleto());

        usuarioExistente.setNumeroIdentificacion(
                usuarioActualizado.getNumeroIdentificacion());

        usuarioExistente.setCorreo(
                usuarioActualizado.getCorreo());

        usuarioExistente.setTelefono(
                usuarioActualizado.getTelefono());

        return usuarioRepository.save(usuarioExistente);
    }

    public void desactivarUsuario(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un usuario con el identificador: " + id));

        usuario.setActivo(false);

        usuarioRepository.save(usuario);
    }

}