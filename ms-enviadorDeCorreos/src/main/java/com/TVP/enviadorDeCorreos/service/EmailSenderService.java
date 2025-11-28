package com.TVP.enviadorDeCorreos.service;

import com.TVP.enviadorDeCorreos.dto.EmailNotification;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailSenderService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:no-reply@tvp.com}")
    private String defaultFrom;

    public void send(EmailNotification notif) {

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(notif.getTo());
        mail.setSubject(notif.getSubject());
        mail.setText(notif.getBody());
        mail.setFrom(
                (notif.getFrom() != null && !notif.getFrom().isBlank())
                        ? notif.getFrom()
                        : defaultFrom
        );

        mailSender.send(mail);
    }
}
