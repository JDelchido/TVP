package com.TVP.Turismo.Service;

import com.TVP.Turismo.entity.Cliente;
import com.TVP.Turismo.entity.CreditCard;
import com.TVP.Turismo.Repository.CreditCardRepository;
import com.TVP.Turismo.Repository.ClienteRepository;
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
    private final ClienteRepository clienteRepo;

    @Transactional
    public CreditCard createIfAbsent(Long clienteId, String brand, String last4) {
        return cardRepo.findByClienteId(clienteId).orElseGet(() -> {
            Cliente c = clienteRepo.findById(clienteId).orElseThrow();
            CreditCard card = CreditCard.builder()
                    .cliente(c)
                    .brand(brand)
                    .last4(last4)
                    .balance(BigDecimal.ZERO)
                    .status(CreditCard.CardStatus.ACTIVE)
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

    /** Recarga saldo (top-up) con retry básico ante conflicto de versión */
    @Transactional
    public CreditCard topup(Long cardId, BigDecimal amount) {
        for (int i=0; i<3; i++) {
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

    /** Debita saldo (charge) con validaciones e intentos por lock optimista */
    @Transactional
    public CreditCard charge(Long cardId, BigDecimal amount) {
        for (int i=0; i<3; i++) {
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
        if (card.getStatus() != CreditCard.CardStatus.ACTIVE) {
            throw new IllegalStateException("Tarjeta bloqueada");
        }
    }
}
