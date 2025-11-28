package com.TVP.Turismo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "credit_cards",
        uniqueConstraints = { @UniqueConstraint(name="uk_card_cliente", columnNames = {"cliente_id"}) })
public class CreditCard {
    
    public enum CardStatus  {ACTIVE, BLOCKED}
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="cliente_id", nullable=false)
    private Cliente cliente;

    @Column(nullable=false, length=4)
    private String last4;                // por seguridad, solo últimos 4

    @Column(nullable=false, length=20)
    private String brand;                // VISA/MC/AMEX…

    @Column(nullable=false, precision=14, scale=2)
    private BigDecimal balance;          // saldo disponible

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=10)
    private CardStatus status;

    @Version
    private Long version;                // bloqueo optimista para concurrencia

    @Column(name="created_at", nullable=false)
    private OffsetDateTime createdAt;

    @Column(name="updated_at", nullable=false)
    private OffsetDateTime updatedAt;

    @PrePersist void onCreate() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
        if (updatedAt == null) updatedAt = createdAt;
        if (status == null) status = CardStatus.ACTIVE;
        if (balance == null) balance = BigDecimal.ZERO;
        if (brand == null) brand = "VISA";
        if (last4 == null) last4 = "0000";
    }

    @PreUpdate void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
