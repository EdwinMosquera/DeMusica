package com.demusica.tienda.controller;

import com.demusica.tienda.model.Cliente;
import com.demusica.tienda.model.Pedido;
import com.demusica.tienda.service.ClienteService;
import com.demusica.tienda.service.FacturaPdfService;
import com.demusica.tienda.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class FacturaController {

    private final PedidoService pedidoService;
    private final ClienteService clienteService;
    private final FacturaPdfService facturaPdfService;

    @GetMapping("/factura/{idPedido}/pdf")
    public ResponseEntity<byte[]> descargarFactura(
            @PathVariable Integer idPedido,
            @AuthenticationPrincipal UserDetails user) {

        if (user == null) {
            throw new AccessDeniedException("Debes iniciar sesion");
        }

        Pedido pedido = pedidoService.buscarPorId(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));

        // Autorizacion: admin/empleado puede ver cualquier factura,
        // un cliente solo puede ver las propias
        boolean esStaff = user.getAuthorities().stream().anyMatch(a ->
                a.equals(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR")) ||
                        a.equals(new SimpleGrantedAuthority("ROLE_EMPLEADO")));

        if (!esStaff) {
            Optional<Cliente> cli = clienteService.porCorreo(user.getUsername());
            if (cli.isEmpty() ||
                    !cli.get().getDocumentoCli().equals(pedido.getCliente().getDocumentoCli())) {
                throw new AccessDeniedException("No tienes acceso a esta factura");
            }
        }

        byte[] pdf = facturaPdfService.generar(pedido);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData(
                "inline",  // "inline" abre en navegador; "attachment" fuerza descarga
                "Factura-Pedido-" + idPedido + ".pdf");
        headers.setCacheControl("no-store");

        return new ResponseEntity<>(pdf, headers, org.springframework.http.HttpStatus.OK);
    }
}