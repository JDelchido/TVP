package com.TVP.Notificaciones.entity;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "email_log")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmailLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String fromAddr;

    @Column(nullable = false, length = 120)
    private String toAddr;

    @Column(nullable = false, length = 200)
    private String subject;

    @Lob
    private String text;

    @Column(nullable = false, length = 20)
    private String status;  // "OK" | "ERROR"

    @Column(length = 400)
    private String errorMessage;

    @Column(nullable = false)
    private OffsetDateTime sentAt;

    @PrePersist
    void prePersist() {
        if (sentAt == null) sentAt = OffsetDateTime.now();
        if (status == null)  status = "OK";
    }
}
