package com.TVP.Turismo.Service;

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
    private final RabbitTemplate rabbitTemplate; // publicar evento/email

    @Transactional
    public Transaccion checkout(Long carritoId) {
        var carrito = carritoRepo.findById(carritoId).orElseThrow();

        var tx = Transaccion.builder()
                .cliente(carrito.getCliente())
                .status(StatusTransaccion.PENDIENTE)
                .total(CarritoService.totalCarrito(carrito))
                .build();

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

        carrito.setEstado("CERRADO");
        carritoRepo.save(carrito);
        var saved = txRepo.save(tx);

        // Evento: podrías enviar notificación de compra (reutiliza tu EmailDTO existente)
        // rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_EMAIL,
        //         new EmailDTO("cliente@dominio.com", "Compra recibida", "Gracias por tu compra", "no-reply@tvp"));

        return saved;
    }
}