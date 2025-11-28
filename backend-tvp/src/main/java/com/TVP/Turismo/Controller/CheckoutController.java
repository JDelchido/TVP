package com.TVP.Turismo.Controller;

import com.TVP.Turismo.Service.CheckoutService;
import com.TVP.Turismo.entity.Transaccion;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    /**
     * Endpoint para procesar el checkout de un carrito.
     * Dispara:
     *  - cálculo de total
     *  - cobro a la tarjeta del cliente
     *  - creación de Transacción
     *  - cierre de carrito
     *  - envío de correo (si el pago fue exitoso)
     */
    @PostMapping("/{carritoId}")
    public ResponseEntity<Transaccion> checkout(@PathVariable Long carritoId) {

        Transaccion transaccion = checkoutService.checkout(carritoId);
        return ResponseEntity.ok(transaccion);
    }
}
