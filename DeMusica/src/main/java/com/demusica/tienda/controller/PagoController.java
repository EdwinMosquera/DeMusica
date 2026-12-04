package com.demusica.tienda.controller;

import com.demusica.tienda.config.PagoConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class PagoController {

    private final PagoConfig pagoConfig;

    @GetMapping("/metodos-de-pago")
    public String metodosDePago(Model m) {
        m.addAttribute("titulo", "Metodos de pago");
        m.addAttribute("pago", pagoConfig);
        return "metodos-pago";
    }

    @GetMapping("/pedido-enviado")
    public String pedidoEnviado(@RequestParam(required = false) Integer id, Model m) {
        m.addAttribute("titulo", "Pedido enviado");
        m.addAttribute("pago", pagoConfig);
        m.addAttribute("idPedido", id);
        return "pedido-enviado";
    }
}
