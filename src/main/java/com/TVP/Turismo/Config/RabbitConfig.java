package com.TVP.Turismo.Config;

import org.aopalliance.aop.Advice;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@EnableRabbit
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE       = "tvp.events";
    public static final String QUEUE_EMAIL    = "tvp.email";
    public static final String ROUTING_EMAIL  = "email.created";

    // (Opcional) Dead-letter
    public static final String DLX            = "tvp.dlx";
    public static final String DLQ_EMAIL      = "tvp.email.dlq";

    // ---------- Infraestructura ----------
    @Bean
    public TopicExchange tvpExchange() { return new TopicExchange(EXCHANGE, true, false); }

    @Bean
    public TopicExchange dlx() { return new TopicExchange(DLX, true, false); }

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(QUEUE_EMAIL)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", ROUTING_EMAIL)
                .build();
    }

    @Bean
    public Queue emailDlq() { return QueueBuilder.durable(DLQ_EMAIL).build(); }

    @Bean
    public Binding emailBinding(Queue emailQueue, TopicExchange tvpExchange) {
        return BindingBuilder.bind(emailQueue).to(tvpExchange).with(ROUTING_EMAIL);
    }

    @Bean
    public Binding emailDlqBinding(Queue emailDlq, TopicExchange dlx) {
        return BindingBuilder.bind(emailDlq).to(dlx).with(ROUTING_EMAIL);
    }

    /** Declara exchange/queue/bindings al iniciar */
    @Bean
    public AmqpAdmin amqpAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    // ---------- JSON converter ----------
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // ---------- Productor ----------
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter jsonMessageConverter) {
        if (connectionFactory instanceof CachingConnectionFactory ccf) {
            ccf.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
            ccf.setPublisherReturns(true);
        }
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        template.setMandatory(true); // avisa si no hay binding (returns)
        template.setReturnsCallback(ret -> System.err.println(
                "❗Return: code=" + ret.getReplyCode() + ", text=" + ret.getReplyText()
                        + ", exchange=" + ret.getExchange() + ", routing=" + ret.getRoutingKey()));
        template.setConfirmCallback((corr, ack, cause) -> {
            if (!ack) System.err.println("❗Publish NACK: corr=" + corr + ", cause=" + cause);
        });
        return template;
    }

    // ---------- Consumidor ----------
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter jsonMessageConverter
    ) {
        SimpleRabbitListenerContainerFactory f = new SimpleRabbitListenerContainerFactory();
        f.setConnectionFactory(connectionFactory);
        f.setMessageConverter(jsonMessageConverter);
        f.setConcurrentConsumers(2);
        f.setMaxConcurrentConsumers(6);
        f.setPrefetchCount(10);
        f.setDefaultRequeueRejected(false); // si falla definitivo → DLQ

        Advice retry = RetryInterceptorBuilder.stateless()
                .maxAttempts(5)
                .backOffOptions(1000, 2.0, 15000) // 1s → 2s → 4s … máx 15s
                .recoverer((msg, cause) ->
                        System.err.println("❗Fallo definitivo, va a DLQ: " + cause.getMessage()))
                .build();
        f.setAdviceChain(retry);
        return f;
    }
}