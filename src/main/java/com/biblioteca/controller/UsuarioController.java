package com.biblioteca.controller;

import com.biblioteca.model.Usuario;
import com.biblioteca.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping({"", "/"})
public String listarUsuarios(
        @RequestParam(required = false) String buscar,
        Model model) {

    model.addAttribute(
            "usuarios",
            usuarioService.buscarUsuarios(buscar));

    model.addAttribute("buscar", buscar);

    return "usuarios/lista";
}

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "usuarios/formulario";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(
            @Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult resultado) {

        if (resultado.hasErrors()) {
            return "usuarios/formulario";
        }

        try {
            usuarioService.guardarUsuario(usuario);
        } catch (IllegalArgumentException ex) {
            resultado.reject("usuario.duplicado", ex.getMessage());
            return "usuarios/formulario";
        }

        return "redirect:/usuarios";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(
            @PathVariable Long id,
            Model model) {

        Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un usuario con el identificador: " + id));

        model.addAttribute("usuario", usuario);

        return "usuarios/formulario";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarUsuario(
            @PathVariable Long id,
            @Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult resultado) {

        if (resultado.hasErrors()) {
            usuario.setId(id);
            return "usuarios/formulario";
        }

        try {
            usuarioService.actualizarUsuario(id, usuario);
        } catch (IllegalArgumentException ex) {
            usuario.setId(id);
            resultado.reject("usuario.duplicado", ex.getMessage());
            return "usuarios/formulario";
        }

        return "redirect:/usuarios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id) {
        usuarioService.desactivarUsuario(id);
        return "redirect:/usuarios";
    }
}