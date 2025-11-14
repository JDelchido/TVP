package com.TVP.Turismo.Repository;

import com.TVP.Turismo.entity.Paquete;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaqueteRepository extends JpaRepository<Paquete, Long> {
    Page<Paquete> findByActivoTrue(Pageable pageable);
}
