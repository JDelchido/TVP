package com.TVP.Notificaciones.service;

import com.TVP.Notificaciones.entity.EmailLog;
import com.TVP.Notificaciones.repository.EmailLogRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class EmailService {

    private final EmailLogRepository repo;

    public EmailService(EmailLogRepository repo) {
        this.repo = repo;
    }

    public void registrarEnvio(String from, String to, String subject, String body, String status, String error) {
        EmailLog log = EmailLog.builder()
                .fromAddr(from)
                .toAddr(to)
                .subject(subject)
                .text(body)
                .status(status == null ? "OK" : status)
                .errorMessage(error)
                .sentAt(OffsetDateTime.now())
                .build();
        repo.save(log);
    }
}
