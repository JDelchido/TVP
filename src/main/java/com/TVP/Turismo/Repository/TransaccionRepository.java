package com.TVP.Turismo.Repository;

import com.TVP.Turismo.entity.Transaccion;
import com.TVP.Turismo.enums.StatusTransaccion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {
    Page<Transaccion> findByClienteId(Long clienteId, Pageable pageable);
    Page<Transaccion> findByStatus(StatusTransaccion status, Pageable pageable);
}
