package com.TVP.Turismo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "paquetes")
public class Paquete {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=160) private String nombre;
    private String descripcion;

    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal precio;

    @Column(nullable=false) private boolean activo = true;
}
