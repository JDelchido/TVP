package com.TVP.Notificaciones.messaging;

import com.TVP.Notificaciones.dto.EmailMessage;
import com.TVP.Notificaciones.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.TVP.Notificaciones.config.RabbitConfig.QUEUE_EMAIL;

@Component
public class EmailConsumer {

    private final EmailService emailService;

    public EmailConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = QUEUE_EMAIL)
    public void onEmailMessage(EmailMessage msg) {
        emailService.registrarEnvio(
                msg.getFrom(),
                msg.getTo(),
                msg.getSubject(),
                msg.getBody(),
                "OK",
                null
        );
        System.out.println("📩 ms-notificaciones recibió mensaje de RabbitMQ y lo registró en email_log.");
    }
}
