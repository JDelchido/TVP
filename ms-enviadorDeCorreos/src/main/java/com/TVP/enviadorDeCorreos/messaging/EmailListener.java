package com.TVP.enviadorDeCorreos.messaging;

import com.TVP.enviadorDeCorreos.dto.EmailNotification;
import com.TVP.enviadorDeCorreos.service.EmailSenderService;
import lombok.RequiredArgsConstructor;
// OJO a estos imports:
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EmailListener {

    private final EmailSenderService emailSenderService;

    // --- DESACTIVAMOS TEMPORALMENTE RabbitMQ ---
    // @RabbitListener(queues = "tvp.email")
    // public void onMessage(EmailNotification message) {
    //     System.out.println("[ms-enviadorDeCorreos] Mensaje desde RabbitMQ para: " + message.getTo());
    //     emailSenderService.send(message);
    //     System.out.println("[ms-enviadorDeCorreos] Correo enviado OK (Rabbit)");
    // }

    // Endpoint SOLO para prueba HTTP
    @PostMapping("/test-email")
    public ResponseEntity<String> enviarCorreoTest(@RequestBody EmailNotification notif) {
        System.out.println("[ms-enviadorDeCorreos] Petición HTTP /test-email para: " + notif.getTo());
        emailSenderService.send(notif);
        return ResponseEntity.ok("Correo enviado correctamente desde ms-enviadorDeCorreos");
    }
}
