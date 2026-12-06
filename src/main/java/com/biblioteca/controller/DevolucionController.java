package com.biblioteca.controller;

import com.biblioteca.service.PrestamoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/devoluciones")
public class DevolucionController {

    private final PrestamoService prestamoService;

    public DevolucionController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping({"", "/"})
    public String listarPendientes(Model model) {

        model.addAttribute(
                "prestamos",
                prestamoService.listarPrestamosActivos());

        return "devoluciones/lista";
    }

    @PostMapping("/registrar/{id}")
    public String registrarDevolucion(
            @PathVariable Long id) {

        prestamoService.registrarDevolucion(id);

        return "redirect:/devoluciones";
    }
}