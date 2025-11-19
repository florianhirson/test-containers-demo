package com.florian.hirson.testcontainersdemo.web;

import com.florian.hirson.testcontainersdemo.messaging.MessageProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing an endpoint to send messages to RabbitMQ via HTTP.
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageProducer producer;

    public MessageController(MessageProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    public ResponseEntity<Void> send(@RequestBody SendMessageRequest request) {
        producer.send(request.routingKey(), request.payload());
        return ResponseEntity.accepted().build();
    }
}
