package com.biblioteca.controller.api;

import com.biblioteca.dto.PrestamoDTO;
import com.biblioteca.model.Prestamo;
import com.biblioteca.service.PrestamoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoRestController {

    private final PrestamoService prestamoService;

    public PrestamoRestController(
            PrestamoService prestamoService) {

        this.prestamoService = prestamoService;
    }

    @GetMapping
    public ResponseEntity<List<Prestamo>> listarPrestamos() {

        return ResponseEntity.ok(
                prestamoService.listarPrestamos());
    }

    @PostMapping
    public ResponseEntity<Prestamo> registrarPrestamo(
            @Valid @RequestBody PrestamoDTO prestamoDTO) {

        Prestamo prestamo =
                prestamoService.registrarPrestamo(
                        prestamoDTO.getUsuarioId(),
                        prestamoDTO.getLibroId(),
                        prestamoDTO.getFechaPrevistaDevolucion());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(prestamo);
    }
}