package com.TVP.Turismo.entity;

import com.TVP.Turismo.enums.StatusTransaccion;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "transacciones")
public class Transaccion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="cliente_id")
    private Cliente cliente;

    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private StatusTransaccion status;

    @Builder.Default
    @OneToMany(mappedBy="transaccion", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<TransaccionItem> items = new ArrayList<>();

    @Column(name="creada_en", nullable=false)
    private OffsetDateTime creadaEn;

    @PrePersist void pre() {
        if (creadaEn == null) creadaEn = OffsetDateTime.now();
    }
}
