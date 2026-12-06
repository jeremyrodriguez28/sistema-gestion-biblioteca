package com.biblioteca.controller;

import com.biblioteca.dto.CuentaAccesoDTO;
import com.biblioteca.model.Rol;
import com.biblioteca.service.CuentaAccesoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cuentas")
public class CuentaAccesoController {

    private final CuentaAccesoService cuentaAccesoService;

    public CuentaAccesoController(
            CuentaAccesoService cuentaAccesoService) {

        this.cuentaAccesoService = cuentaAccesoService;
    }

    @GetMapping({"", "/"})
    public String listarCuentas(Model model) {

        model.addAttribute(
                "cuentas",
                cuentaAccesoService.listarCuentas());

        return "cuentas/lista";
    }

    @GetMapping("/nueva")
    public String mostrarFormulario(Model model) {

        model.addAttribute(
                "cuentaDTO",
                new CuentaAccesoDTO());

        model.addAttribute(
                "roles",
                Rol.values());

        return "cuentas/formulario";
    }

    @PostMapping("/guardar")
    public String guardarCuenta(
            @Valid
            @ModelAttribute("cuentaDTO")
            CuentaAccesoDTO cuentaDTO,
            BindingResult resultado,
            Model model) {

        if (resultado.hasErrors()) {
            model.addAttribute("roles", Rol.values());
            return "cuentas/formulario";
        }

        try {

            cuentaAccesoService.crearCuenta(
                    cuentaDTO.getNombreUsuario(),
                    cuentaDTO.getContrasena(),
                    cuentaDTO.getRol());

        } catch (IllegalArgumentException ex) {

            resultado.reject(
                    "cuenta.error",
                    ex.getMessage());

            model.addAttribute("roles", Rol.values());

            return "cuentas/formulario";
        }

        return "redirect:/cuentas";
    }

    @PostMapping("/desactivar/{id}")
public String desactivarCuenta(
        @PathVariable Long id,
        org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

    try {

        cuentaAccesoService.desactivarCuenta(id);

        redirectAttributes.addFlashAttribute(
                "mensajeExito",
                "La cuenta fue desactivada correctamente.");

    } catch (IllegalArgumentException ex) {

        redirectAttributes.addFlashAttribute(
                "mensajeError",
                ex.getMessage());
    }

    return "redirect:/cuentas";
}

    @PostMapping("/activar/{id}")
public String activarCuenta(
        @PathVariable Long id,
        org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

    try {

        cuentaAccesoService.activarCuenta(id);

        redirectAttributes.addFlashAttribute(
                "mensajeExito",
                "La cuenta fue activada correctamente.");

    } catch (IllegalArgumentException ex) {

        redirectAttributes.addFlashAttribute(
                "mensajeError",
                ex.getMessage());
    }

    return "redirect:/cuentas";
}
}