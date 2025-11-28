package com.TVP.Pagos.service;

import com.TVP.Pagos.entity.CreditCard;
import com.TVP.Pagos.entity.CreditCard.CardStatus;
import com.TVP.Pagos.repository.CreditCardRepository;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class CreditCardService {

    private final CreditCardRepository cardRepo;

    @Transactional
    public CreditCard createIfAbsent(Long clienteId, String brand, String last4) {
        return cardRepo.findByClienteId(clienteId).orElseGet(() -> {
            CreditCard card = CreditCard.builder()
                    .clienteId(clienteId)
                    .brand(brand)
                    .last4(last4)
                    .balance(BigDecimal.ZERO)
                    .status(CardStatus.ACTIVE)
                    .createdAt(OffsetDateTime.now())
                    .updatedAt(OffsetDateTime.now())
                    .build();
            return cardRepo.save(card);
        });
    }

    @Transactional(readOnly = true)
    public CreditCard getByCliente(Long clienteId) {
        return cardRepo.findByClienteId(clienteId).orElseThrow();
    }

    @Transactional
    public CreditCard topup(Long cardId, BigDecimal amount) {
        for (int i = 0; i < 3; i++) {
            try {
                CreditCard card = cardRepo.findById(cardId).orElseThrow();
                ensureActive(card);
                card.setBalance(card.getBalance().add(amount));
                return cardRepo.save(card);
            } catch (OptimisticLockException e) {
                if (i == 2) throw e;
            }
        }
        throw new IllegalStateException("No se pudo recargar por conflictos concurrentes.");
    }

    @Transactional
    public CreditCard charge(Long cardId, BigDecimal amount) {
        for (int i = 0; i < 3; i++) {
            try {
                CreditCard card = cardRepo.findById(cardId).orElseThrow();
                ensureActive(card);
                if (card.getBalance().compareTo(amount) < 0) {
                    throw new IllegalStateException("Fondos insuficientes");
                }
                card.setBalance(card.getBalance().subtract(amount));
                return cardRepo.save(card);
            } catch (OptimisticLockException e) {
                if (i == 2) throw e;
            }
        }
        throw new IllegalStateException("No se pudo debitar por conflictos concurrentes.");
    }

    private void ensureActive(CreditCard card) {
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("Tarjeta bloqueada");
        }
    }
}
