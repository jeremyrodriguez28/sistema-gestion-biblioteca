package com.biblioteca.controller.api;

import com.biblioteca.model.Prestamo;
import com.biblioteca.service.PrestamoService;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/devoluciones")
public class DevolucionRestController {

    private final PrestamoService prestamoService;

    public DevolucionRestController(
            PrestamoService prestamoService) {

        this.prestamoService = prestamoService;
    }

    @PostMapping("/{id}")
    public ResponseEntity<Prestamo> registrarDevolucion(
            @PathVariable Long id) {

        Prestamo prestamo =
                prestamoService.registrarDevolucion(id);

        return ResponseEntity.ok(prestamo);
    }
}