package com.TVP.Turismo.Service;

import com.TVP.Turismo.DTO.EmailMessage;
import com.TVP.Turismo.entity.*;
import com.TVP.Turismo.enums.StatusTransaccion;
import com.TVP.Turismo.Repository.CarritoRepository;
import com.TVP.Turismo.Repository.TransaccionRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

import static com.TVP.Turismo.Config.RabbitConfig.EXCHANGE;
import static com.TVP.Turismo.Config.RabbitConfig.ROUTING_EMAIL;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final CarritoRepository carritoRepo;
    private final TransaccionRepository txRepo;
    private final CreditCardService cardService;   // servicio para manejo de tarjeta
    private final RabbitTemplate rabbitTemplate;   // productor para notificaciones

    @Transactional
    public Transaccion checkout(Long carritoId) {

        // ------------------------------
        // 1. Obtener carrito
        // ------------------------------
        var carrito = carritoRepo.findById(carritoId)
                .orElseThrow(() -> new IllegalArgumentException("Carrito no encontrado: " + carritoId));

        var cliente = carrito.getCliente();
        var total = CarritoService.totalCarrito(carrito);

        // ------------------------------
        // 2. Intentar cobrar tarjeta
        // ------------------------------
        CreditCard card;
        try {
            card = cardService.getByCliente(cliente.getId());
        } catch (Exception ex) {
            throw new IllegalStateException("El cliente no tiene tarjeta registrada.");
        }

        boolean suficiente = false;

        try {
            // si no hay fondos o la tarjeta está bloqueada,
            // el servicio lanzará excepción
            cardService.charge(card.getId(), total);
            suficiente = true;
        } catch (Exception ex) {
            suficiente = false;
        }

        // ------------------------------
        // 3. Crear transacción según resultado
        // ------------------------------
        StatusTransaccion estado = suficiente
                ? StatusTransaccion.EXITOSA
                : StatusTransaccion.RECHAZADA;

        var tx = Transaccion.builder()
                .cliente(cliente)
                .status(estado)
                .total(total)
                .build();

        // Copiar items del carrito → transacción
        tx.setItems(
                carrito.getItems().stream().map(i ->
                        TransaccionItem.builder()
                                .transaccion(tx)
                                .paquete(i.getPaquete())
                                .cantidad(i.getCantidad())
                                .precioUnitario(i.getPrecioUnitario())
                                .build()
                ).collect(Collectors.toList())
        );

        // ------------------------------
        // 4. Cerrar carrito
        // ------------------------------
        carrito.setEstado("CERRADO");
        carritoRepo.save(carrito);

        // ------------------------------
        // 5. Guardar transacción
        // ------------------------------
        var saved = txRepo.save(tx);

        // ------------------------------
        // 6. Notificación via RabbitMQ
        // ------------------------------
        if (suficiente) {
            try {
                EmailMessage msg = new EmailMessage(
                        cliente.getEmail(),
                        "Compra EXITOSA - TVP Turismo",
                        "Hola " + cliente.getNombre()
                                + ",\n\nTu compra ha sido procesada con éxito por un valor de: $"
                                + total
                                + ".\n\nGracias por comprar con TVP Turismo.",
                        "no-reply@tvp-turismo.co"
                );

                // Se envía al exchange / routing configurados en RabbitConfig
                rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_EMAIL, msg);

            } catch (Exception e) {
                // No queremos tumbar la transacción si falla el envío de correo
                System.err.println("[CheckoutService] Error enviando correo de confirmación: " + e.getMessage());
            }
        }

        return saved;
    }
}
