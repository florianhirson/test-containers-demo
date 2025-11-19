package com.florian.hirson.testcontainersdemo.messaging;

import com.florian.hirson.testcontainersdemo.config.RabbitMQDemoConfiguration;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Simple producer that sends messages to the demo topic exchange.
 */
@Component
public class MessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public MessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void send(String routingKey, Object payload) {
        rabbitTemplate.convertAndSend(RabbitMQDemoConfiguration.EXCHANGE_NAME, routingKey, payload);
    }
}
