package com.TVP.Turismo.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.TVP.Turismo.DTO.EmailDTO;
import com.TVP.Turismo.Service.EmailService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/mail")
@RequiredArgsConstructor
public class EmailController {

    private final EmailService service;

    @PostMapping("/envio")
    public ResponseEntity<String> enviar(@RequestBody EmailDTO dto) {

        service.enviarMail(dto);  // ya no esperamos Long

        return ResponseEntity.accepted()
                .body("TVP Turismo: evento de correo generado y enviado a ms-notificaciones.");
    }
}
