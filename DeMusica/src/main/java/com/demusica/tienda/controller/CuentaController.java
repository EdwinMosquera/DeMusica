package com.demusica.tienda.controller;

import com.demusica.tienda.service.RecuperacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Cuenta del usuario conectado: por ahora, cambiar su contrasena.
 *
 * Quien olvido la contrasena no entra aqui (necesita estar conectado): debe
 * escribirle a la tienda para que el administrador se la restablezca desde
 * el panel.
 */
@Controller
@RequestMapping("/mi-cuenta")
@RequiredArgsConstructor
public class CuentaController {

    private final RecuperacionService recuperacionService;

    @GetMapping("/clave")
    public String formCambio(Model model) {
        model.addAttribute("titulo", "Cambiar contrasena");
        return "cambiar-clave";
    }

    @PostMapping("/clave")
    public String cambiar(@RequestParam String claveActual,
                          @RequestParam String clave,
                          @RequestParam String confirmacion,
                          Principal principal,
                          Model model,
                          RedirectAttributes ra) {

        if (principal == null) {
            return "redirect:/login";
        }
        try {
            recuperacionService.cambiarConClaveActual(
                    principal.getName(), claveActual, clave, confirmacion);
            ra.addFlashAttribute("mensaje", "Tu contrasena quedo cambiada.");
            return "redirect:/mi-cuenta/clave";

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("titulo", "Cambiar contrasena");
            return "cambiar-clave";
        }
    }
}
