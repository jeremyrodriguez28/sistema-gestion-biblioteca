package com.biblioteca.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class PrestamoDTO {

    @NotNull(message = "Debe seleccionar un usuario")
    private Long usuarioId;

    @NotNull(message = "Debe seleccionar un libro")
    private Long libroId;

    @NotNull(message = "Debe indicar la fecha prevista de devolución")
    @FutureOrPresent(
            message = "La fecha prevista de devolución no puede estar en el pasado")
    private LocalDate fechaPrevistaDevolucion;

    public PrestamoDTO() {
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getLibroId() {
        return libroId;
    }

    public void setLibroId(Long libroId) {
        this.libroId = libroId;
    }

    public LocalDate getFechaPrevistaDevolucion() {
        return fechaPrevistaDevolucion;
    }

    public void setFechaPrevistaDevolucion(
            LocalDate fechaPrevistaDevolucion) {

        this.fechaPrevistaDevolucion =
                fechaPrevistaDevolucion;
    }
}