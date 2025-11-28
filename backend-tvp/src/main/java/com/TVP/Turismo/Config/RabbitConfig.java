package com.TVP.Turismo.Config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@EnableRabbit
@Configuration
public class RabbitConfig {

    // --- Nombres de Exchange / Routing / Queue compartidos con ms-enviadorDeCorreos ---
    public static final String EXCHANGE = "tvp.events";
    public static final String ROUTING_EMAIL = "email.created";
    public static final String QUEUE_EMAIL = "tvp.email";

    // --- Exchange tipo Topic ---
    @Bean
    public TopicExchange tvpExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    // --- Cola durable para correos ---
    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(QUEUE_EMAIL).build();
    }

    // --- Binding: une cola con exchange usando la routing key ---
    @Bean
    public Binding emailBinding(Queue emailQueue, TopicExchange tvpExchange) {
        return BindingBuilder
                .bind(emailQueue)
                .to(tvpExchange)
                .with(ROUTING_EMAIL);
    }

    // --- JSON converter para producir/consumir mensajes como JSON ---
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // --- RabbitTemplate configurado con JSON ---
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter jsonMessageConverter) {

        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }
}
