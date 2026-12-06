package com.biblioteca.controller;

import com.biblioteca.model.EstadoPrestamo;
import com.biblioteca.service.LibroService;
import com.biblioteca.service.PrestamoService;
import com.biblioteca.service.UsuarioService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final LibroService libroService;
    private final UsuarioService usuarioService;
    private final PrestamoService prestamoService;

    public InicioController(
            LibroService libroService,
            UsuarioService usuarioService,
            PrestamoService prestamoService) {

        this.libroService = libroService;
        this.usuarioService = usuarioService;
        this.prestamoService = prestamoService;
    }

    @GetMapping("/")
    public String inicio(Model model) {

        long cantidadLibros =
                libroService.listarLibros().size();

        long cantidadUsuarios =
                usuarioService.listarUsuarios().size();

        long prestamosActivos =
                prestamoService.listarPrestamosActivos().size();

        long prestamosDevueltos =
                prestamoService.buscarHistorial(
                        null,
                        EstadoPrestamo.DEVUELTO)
                        .size();

        model.addAttribute(
                "cantidadLibros",
                cantidadLibros);

        model.addAttribute(
                "cantidadUsuarios",
                cantidadUsuarios);

        model.addAttribute(
                "prestamosActivos",
                prestamosActivos);

        model.addAttribute(
                "prestamosDevueltos",
                prestamosDevueltos);

        return "inicio";
    }
}