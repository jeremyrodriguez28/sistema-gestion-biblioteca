package com.biblioteca.controller;

import com.biblioteca.model.EstadoPrestamo;
import com.biblioteca.service.PrestamoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/historial")
public class HistorialController {

    private final PrestamoService prestamoService;

    public HistorialController(
            PrestamoService prestamoService) {

        this.prestamoService = prestamoService;
    }

    @GetMapping({"", "/"})
    public String mostrarHistorial(
            @RequestParam(required = false) String buscar,
            @RequestParam(required = false) EstadoPrestamo estado,
            Model model) {

        model.addAttribute(
                "prestamos",
                prestamoService.buscarHistorial(buscar, estado));

        model.addAttribute("buscar", buscar);
        model.addAttribute("estadoSeleccionado", estado);
        model.addAttribute("fechaActual", LocalDate.now());

        return "historial/lista";
    }
}