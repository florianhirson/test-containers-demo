package com.florian.hirson.testcontainersdemo;

import com.florian.hirson.testcontainersdemo.config.RabbitMQDemoConfiguration;
import com.florian.hirson.testcontainersdemo.messaging.MessageProducer;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class RabbitMqTopicExchangeIntegrationTest {

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer(
            DockerImageName.parse("rabbitmq:3.13-management")
    );

    @DynamicPropertySource
    static void rabbitProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.rabbitmq.host", rabbit::getHost);
        registry.add("spring.rabbitmq.port", rabbit::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbit::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbit::getAdminPassword);
    }

    @Autowired
    private MessageProducer producer;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    void should_route_message_to_demo_queue_via_topic_exchange() {
        // Given
        String routingKey = "demo.test"; // matches pattern demo.#
        String payload = "hello-topic";

        // When
        producer.send(routingKey, payload);

        // Then: receive from the queue and assert
        Object received = rabbitTemplate.receiveAndConvert(RabbitMQDemoConfiguration.QUEUE_NAME, 5000);
        assertThat(received)
                .isInstanceOf(String.class)
                .isEqualTo(payload);
    }
}
