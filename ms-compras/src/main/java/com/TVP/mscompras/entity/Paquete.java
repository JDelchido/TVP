package com.TVP.mscompras.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "paquetes")
public class Paquete {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=160)
    private String nombre;

    private String descripcion;

    @Column(nullable=false)
    private Double precio;

    @Column(nullable=false)
    private boolean activo = true;
}
