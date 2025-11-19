package com.florian.hirson.testcontainersdemo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Simple RabbitMQ configuration demonstrating a topic exchange routing to a queue.
 */
@Configuration
public class RabbitMQDemoConfiguration {

    public static final String EXCHANGE_NAME = "demo.topic";
    public static final String QUEUE_NAME = "demo.queue";
    public static final String ROUTING_PATTERN = "demo.#"; // any routing keys starting with "demo."

    @Bean
    public TopicExchange demoTopicExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue demoQueue() {
        return new Queue(QUEUE_NAME, false);
    }

    @Bean
    public Binding demoBinding(Queue demoQueue, TopicExchange demoTopicExchange) {
        return BindingBuilder.bind(demoQueue).to(demoTopicExchange).with(ROUTING_PATTERN);
    }
}
