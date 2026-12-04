package com.demusica.tienda.controller;

import com.demusica.tienda.dto.CheckoutRequestDTO;
import com.demusica.tienda.dto.CheckoutResponseDTO;
import com.demusica.tienda.model.Cliente;
import com.demusica.tienda.service.ClienteService;
import com.demusica.tienda.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final PedidoService pedidoService;
    private final ClienteService clienteService;

    @PostMapping
    public ResponseEntity<CheckoutResponseDTO> checkout(
            @RequestBody CheckoutRequestDTO req,
            @AuthenticationPrincipal UserDetails user) {

        if (user == null) {
            return ResponseEntity.status(401).body(
                    new CheckoutResponseDTO(false, null, "Debes iniciar sesion"));
        }

        Optional<Cliente> cli = clienteService.porCorreo(user.getUsername());
        if (cli.isEmpty()) {
            return ResponseEntity.status(403).body(
                    new CheckoutResponseDTO(false, null, "Solo clientes pueden hacer pedidos"));
        }

        if (req.getItems() == null || req.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new CheckoutResponseDTO(false, null, "El carrito esta vacio"));
        }

        try {
            List<PedidoService.LineaPedidoInput> lineas = req.getItems().stream()
                    .map(it -> new PedidoService.LineaPedidoInput(it.getIdProducto(), it.getCantidad()))
                    .toList();

            var pedido = pedidoService.crearPedidoCliente(
                    cli.get().getDocumentoCli(), lineas);

            return ResponseEntity.ok(new CheckoutResponseDTO(
                    true, pedido.getIdPedidoPed(),
                    "Pedido #" + pedido.getIdPedidoPed() + " creado correctamente"));

        } catch (IllegalStateException | IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(
                    new CheckoutResponseDTO(false, null, ex.getMessage()));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(500).body(
                    new CheckoutResponseDTO(false, null, "Error procesando el pedido"));
        }
    }
}
