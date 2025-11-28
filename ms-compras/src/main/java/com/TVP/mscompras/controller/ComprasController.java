package com.TVP.mscompras.controller;

import com.TVP.mscompras.entity.Carrito;
import com.TVP.mscompras.entity.Paquete;
import com.TVP.mscompras.repository.PaqueteRepository;
import com.TVP.mscompras.service.CarritoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compras")
@RequiredArgsConstructor
public class ComprasController {

    private final PaqueteRepository paqueteRepo;
    private final CarritoService carritoService;

    @GetMapping("/paquetes")
    public List<Paquete> listarPaquetes() {
        return paqueteRepo.findAll();
    }

    @PostMapping("/carrito/{clienteId}/agregar")
    public Carrito agregarItem(@PathVariable Long clienteId,
                               @RequestParam Long paqueteId,
                               @RequestParam(defaultValue="1") int cantidad) {
        return carritoService.agregarItem(clienteId, paqueteId, cantidad);
    }

    @GetMapping("/carrito/{clienteId}/actual")
    public ResponseEntity<Carrito> actual(@PathVariable Long clienteId) {
        return ResponseEntity.ok(carritoService.obtenerOCrear(clienteId));
    }
}
