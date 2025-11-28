package com.TVP.Turismo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "carritos_items")
public class CarritoItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="carrito_id")
    private Carrito carrito;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="paquete_id")
    private Paquete paquete;

    @Column(nullable=false) private Integer cantidad;

    @Column(name="precio_unitario", nullable=false, precision=12, scale=2)
    private BigDecimal precioUnitario;
}
