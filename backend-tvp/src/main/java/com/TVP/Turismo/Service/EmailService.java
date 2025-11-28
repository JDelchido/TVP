package com.TVP.Turismo.Service;

import java.time.OffsetDateTime;

import org.springframework.stereotype.Service;

import com.TVP.Turismo.DTO.EmailDTO;

@Service
public class EmailService {

    public void enviarMail(EmailDTO dto) {
        OffsetDateTime fechaActual = OffsetDateTime.now();

        System.out.println("Backend-TVP: se generó un evento de notificación.");
        System.out.println("Destinatario: " + dto.getTo());
        System.out.println("Asunto: " + dto.getSubject());
        System.out.println("Fecha de generación del evento: " + fechaActual);

        // Aquí luego enviaremos el evento a ms-notificaciones (HTTP o RabbitMQ)
        // Por ahora solo se simula la operación
    }
}
