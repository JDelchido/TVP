package com.TVP.Turismo.Controller;

import com.TVP.Turismo.entity.*;
import com.TVP.Turismo.enums.StatusTransaccion;
import com.TVP.Turismo.Repository.*;
import com.TVP.Turismo.Service.CarritoService;
import com.TVP.Turismo.Service.CheckoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final ClienteRepository clienteRepo;
    private final PaqueteRepository paqueteRepo;
    private final CarritoService carritoService;
    private final CheckoutService checkoutService;
    private final TransaccionRepository txRepo;

    // ---- Clientes / Paquetes
    @GetMapping("/clientes/{id}")
    public ResponseEntity<Cliente> getCliente(@PathVariable Long id) {
        return ResponseEntity.of(clienteRepo.findById(id));
    }

    @GetMapping("/paquetes")
    public Page<Paquete> listPaquetes(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size) {
        return paqueteRepo.findByActivoTrue(
                PageRequest.of(page, size, Sort.by("id").descending())
        );
    }

    // ---- Carrito
    @PostMapping("/carritos/{clienteId}/items")
    public Carrito addItem(@PathVariable Long clienteId,
                           @RequestParam Long paqueteId,
                           @RequestParam(defaultValue = "1") int cantidad) {
        return carritoService.agregarItem(clienteId, paqueteId, cantidad);
    }

    @GetMapping("/carritos/{clienteId}/actual")
    public ResponseEntity<Carrito> carritoActual(@PathVariable Long clienteId) {
        return ResponseEntity.ok(carritoService.obtenerOCrearCarrito(clienteId));
    }

    // ---- Checkout / Transacciones
    // NOTA: este endpoint se renombra para no chocar con CheckoutController (/api/checkout/{carritoId})
    @PostMapping("/checkout-simple/{carritoId}")
    public Transaccion checkoutSimple(@PathVariable Long carritoId) {
        return checkoutService.checkout(carritoId);
    }

    @GetMapping("/transacciones")
    public Page<Transaccion> listTx(@RequestParam(required = false) Long clienteId,
                                    @RequestParam(required = false) StatusTransaccion status,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("id").descending());
        if (clienteId != null) return txRepo.findByClienteId(clienteId, pageable);
        if (status != null) return txRepo.findByStatus(status, pageable);
        return txRepo.findAll(pageable);
    }

    // ---- Clientes / Paquetes
@PostMapping("/clientes")
public ResponseEntity<Cliente> createCliente(@RequestBody Cliente cliente) {

    // Evitar duplicar clientes con el mismo email
    if (clienteRepo.findByEmail(cliente.getEmail()).isPresent()) {
        return ResponseEntity.badRequest().build();
    }

    Cliente saved = clienteRepo.save(cliente);
    return ResponseEntity.ok(saved);
}
}
