package com.biblioteca.controller;

import com.biblioteca.dto.PrestamoDTO;
import com.biblioteca.service.LibroService;
import com.biblioteca.service.PrestamoService;
import com.biblioteca.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;
    private final UsuarioService usuarioService;
    private final LibroService libroService;

    public PrestamoController(
            PrestamoService prestamoService,
            UsuarioService usuarioService,
            LibroService libroService) {

        this.prestamoService = prestamoService;
        this.usuarioService = usuarioService;
        this.libroService = libroService;
    }

    @GetMapping({"", "/"})
    public String listarPrestamos(Model model) {

        model.addAttribute(
                "prestamos",
                prestamoService.listarPrestamos());

        return "prestamos/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {

        model.addAttribute(
                "prestamoDTO",
                new PrestamoDTO());

        cargarDatosFormulario(model);

        return "prestamos/formulario";
    }

    @PostMapping("/guardar")
    public String guardarPrestamo(
            @Valid
            @ModelAttribute("prestamoDTO")
            PrestamoDTO prestamoDTO,
            BindingResult resultado,
            Model model) {

        if (resultado.hasErrors()) {
            cargarDatosFormulario(model);
            return "prestamos/formulario";
        }

        try {

            prestamoService.registrarPrestamo(
                    prestamoDTO.getUsuarioId(),
                    prestamoDTO.getLibroId(),
                    prestamoDTO.getFechaPrevistaDevolucion());

        } catch (IllegalArgumentException ex) {

            resultado.reject(
                    "prestamo.error",
                    ex.getMessage());

            cargarDatosFormulario(model);

            return "prestamos/formulario";
        }

        return "redirect:/prestamos";
    }

    private void cargarDatosFormulario(Model model) {

        model.addAttribute(
                "usuarios",
                usuarioService.listarUsuarios());

        model.addAttribute(
                "libros",
                libroService.listarLibrosDisponibles());
    }
}