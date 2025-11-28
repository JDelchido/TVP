package com.TVP.mscompras.repository;

import com.TVP.mscompras.entity.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    Optional<Carrito> findFirstByClienteIdAndEstado(Long clienteId, String estado);
}
