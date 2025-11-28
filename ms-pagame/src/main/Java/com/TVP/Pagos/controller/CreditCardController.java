package com.TVP.Pagos.controller;

import com.TVP.Pagos.dto.CardChargeDTO;
import com.TVP.Pagos.dto.CardCreateDTO;
import com.TVP.Pagos.dto.CardTopupDTO;
import com.TVP.Pagos.entity.CreditCard;
import com.TVP.Pagos.service.CreditCardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CreditCardController {

    private final CreditCardService cardService;

    /** Crea tarjeta para un cliente (si no existe) */
    @PostMapping
    public ResponseEntity<CreditCard> create(@Valid @RequestBody CardCreateDTO dto) {
        var card = cardService.createIfAbsent(dto.clienteId(), dto.brand(), dto.last4());
        return ResponseEntity.ok(card);
    }

    /** Obtiene tarjeta por cliente */
    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<CreditCard> getByCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(cardService.getByCliente(clienteId));
    }

    /** Recargar saldo */
    @PostMapping("/{cardId}/topup")
    public ResponseEntity<CreditCard> topup(@PathVariable Long cardId,
                                            @Valid @RequestBody CardTopupDTO dto) {
        return ResponseEntity.ok(cardService.topup(cardId, dto.amount()));
    }

    /** Debitar saldo */
    @PostMapping("/{cardId}/charge")
    public ResponseEntity<CreditCard> charge(@PathVariable Long cardId,
                                             @Valid @RequestBody CardChargeDTO dto) {
        return ResponseEntity.ok(cardService.charge(cardId, dto.amount()));
    }
}
