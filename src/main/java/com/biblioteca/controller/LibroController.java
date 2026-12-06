package com.biblioteca.controller;

import com.biblioteca.model.Libro;
import com.biblioteca.service.LibroService;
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
@RequestMapping("/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping({"", "/"})
    public String listarLibros(
            @RequestParam(required = false) String buscar,
            Model model) {

        model.addAttribute("libros",
                libroService.buscarLibros(buscar));

        model.addAttribute("buscar", buscar);

        return "libros/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("libro", new Libro());
        return "libros/formulario";
    }

    @PostMapping("/guardar")
    public String guardarLibro(
            @Valid @ModelAttribute("libro") Libro libro,
            BindingResult resultado) {

        if (resultado.hasErrors()) {
            return "libros/formulario";
        }

        libroService.guardarLibro(libro);

        return "redirect:/libros";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(
            @PathVariable Long id,
            Model model) {

        Libro libro = libroService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un libro con el identificador: " + id));

        model.addAttribute("libro", libro);

        return "libros/formulario";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizarLibro(
            @PathVariable Long id,
            @Valid @ModelAttribute("libro") Libro libro,
            BindingResult resultado) {

        if (resultado.hasErrors()) {
            libro.setId(id);
            return "libros/formulario";
        }

        libroService.actualizarLibro(id, libro);

        return "redirect:/libros";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarLibro(@PathVariable Long id) {
        libroService.desactivarLibro(id);
        return "redirect:/libros";
    }
}