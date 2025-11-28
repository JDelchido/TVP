package com.TVP.Turismo.Service;

import com.TVP.Turismo.entity.*;
import com.TVP.Turismo.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CarritoService {
    private final ClienteRepository clienteRepo;
    private final CarritoRepository carritoRepo;
    private final PaqueteRepository paqueteRepo;

    @Transactional
    public Carrito obtenerOCrearCarrito(Long clienteId) {
        return carritoRepo.findFirstByClienteIdAndEstadoOrderByCreadoEnDesc(clienteId, "ABIERTO")
                .orElseGet(() -> {
                    var cliente = clienteRepo.findById(clienteId).orElseThrow();
                    Carrito c = new Carrito();
                    c.setCliente(cliente);
                    c.setEstado("ABIERTO");
                    return carritoRepo.save(c);
                });
    }

    @Transactional
    public Carrito agregarItem(Long clienteId, Long paqueteId, int cantidad) {
        var carrito = obtenerOCrearCarrito(clienteId);
        var paquete = paqueteRepo.findById(paqueteId).orElseThrow();

        var item = CarritoItem.builder()
                .carrito(carrito)
                .paquete(paquete)
                .cantidad(cantidad)
                .precioUnitario(paquete.getPrecio())
                .build();

        carrito.getItems().add(item);
        return carritoRepo.save(carrito);
    }

    public static BigDecimal totalCarrito(Carrito c) {
        return c.getItems().stream()
                .map(i -> i.getPrecioUnitario().multiply(BigDecimal.valueOf(i.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}