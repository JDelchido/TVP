package com.TVP.Turismo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "clientes")
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=120) private String nombre;
    @Column(nullable=false, unique=true, length=160) private String email;

    @Column(name="creado_en", nullable=false)
    private OffsetDateTime creadoEn;

    @PrePersist void pre() {
        if (creadoEn == null) creadoEn = OffsetDateTime.now();
    }
}
