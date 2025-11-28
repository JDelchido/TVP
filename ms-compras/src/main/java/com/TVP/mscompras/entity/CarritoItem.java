package com.TVP.mscompras.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "carrito_items")
public class CarritoItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="carrito_id")
    private Carrito carrito;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="paquete_id")
    private Paquete paquete;

    @Column(nullable=false)
    private Integer cantidad;
}
