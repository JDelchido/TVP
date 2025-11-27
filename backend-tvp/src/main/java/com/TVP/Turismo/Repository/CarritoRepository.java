package com.TVP.Turismo.Repository;

import com.TVP.Turismo.entity.Carrito;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    @EntityGraph(attributePaths = {"items", "items.paquete"})
    Optional<Carrito> findFirstByClienteIdAndEstadoOrderByCreadoEnDesc(Long clienteId, String estado);
}
