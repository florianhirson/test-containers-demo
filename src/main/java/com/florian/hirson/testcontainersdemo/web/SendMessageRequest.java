package com.florian.hirson.testcontainersdemo.web;

/**
 * Request body to send a message through HTTP.
 */
public record SendMessageRequest(
        String routingKey,
        String payload
) {}
