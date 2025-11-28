package com.TVP.mscompras.service;

import com.TVP.mscompras.entity.*;
import com.TVP.mscompras.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoRepository carritoRepo;
    private final PaqueteRepository paqueteRepo;

    @Transactional
    public Carrito obtenerOCrear(Long clienteId) {
        return carritoRepo.findFirstByClienteIdAndEstado(clienteId, "ABIERTO")
                .orElseGet(() -> carritoRepo.save(
                        Carrito.builder()
                                .clienteId(clienteId)
                                .estado("ABIERTO")
                                .build()
                ));
    }

    @Transactional
    public Carrito agregarItem(Long clienteId, Long paqueteId, int cantidad) {

        var carrito = obtenerOCrear(clienteId);
        var paquete = paqueteRepo.findById(paqueteId).orElseThrow();

        var item = CarritoItem.builder()
                .carrito(carrito)
                .paquete(paquete)
                .cantidad(cantidad)
                .build();

        carrito.getItems().add(item);

        return carritoRepo.save(carrito);
    }
}
