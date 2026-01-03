package com.florian.hirson.testcontainersdemo;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.output.Slf4jLogConsumer;
import org.testcontainers.containers.output.ToStringConsumer;
import org.testcontainers.containers.output.OutputFrame;
import org.testcontainers.utility.DockerImageName;

import org.testcontainers.containers.wait.strategy.Wait;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class ContainerLogsDemoTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(ContainerLogsDemoTest.class);

    @Test
    void getLogsDemo() {
        try (var container = new GenericContainer<>(DockerImageName.parse("alpine:latest"))
                .withCommand("echo", "Hello from Testcontainers!")) {
            container.start();

            // getLogs() retrieves the full logs of the container
            String logs = container.getLogs();
            LOGGER.info("{}", logs);

            assertThat(logs).contains("Hello from Testcontainers!");
        }
    }

    @Test
    void slf4jLogConsumerDemo() {
        // Slf4jLogConsumer pipes container logs to an SLF4J logger
        try (var container = new GenericContainer<>(DockerImageName.parse("alpine:latest"))
                .withCommand("sh", "-c", "echo 'Streaming log message 1'; sleep 1; echo 'Streaming log message 2'")
                .withLogConsumer(new Slf4jLogConsumer(LOGGER))) {
            container.start();
            await().atMost(5, TimeUnit.SECONDS).until(() -> !container.isRunning());
            assertThat(container.getLogs()).contains("Streaming log message 2");
        }
    }

    @Test
    void toStringConsumerDemo() {
        ToStringConsumer toStringConsumer = new ToStringConsumer();
        try (var container = new GenericContainer<>(DockerImageName.parse("alpine:latest"))
                .withCommand("echo", "Captured log message")
                .withLogConsumer(toStringConsumer)) {
            container.start();

            // ToStringConsumer captures logs as they are produced
            String capturedOutput = toStringConsumer.toUtf8String();
            LOGGER.info("Captured Output: {}", capturedOutput);
            assertThat(capturedOutput).contains("Captured log message");
        }
    }

    @Test
    void followOutputDemo() {
        try (var container = new GenericContainer<>(DockerImageName.parse("alpine:latest"))
                .withCommand("sh", "-c", "echo 'First message'; sleep 2; echo 'Second message'")) {
            container.start();

            ToStringConsumer consumer = new ToStringConsumer();
            // followOutput can be used to start following output after the container has started
            container.followOutput(consumer, OutputFrame.OutputType.STDOUT);

            // Wait for the container to finish or for a specific log message
            // In a real scenario, you might want to use WaitStrategy, but this demo shows log following
            await().atMost(10, TimeUnit.SECONDS).until(() -> !container.isRunning());

            String followedOutput = consumer.toUtf8String();
            LOGGER.info("Followed Output: {}", followedOutput);
            assertThat(followedOutput).contains("Second message");
        }
    }

    @Test
    void logMessageWaitStrategyDemo() {
        try (var container = new GenericContainer<>(DockerImageName.parse("alpine:latest"))
                .withCommand("sh", "-c", "sleep 2; echo 'READY'")
                .waitingFor(Wait.forLogMessage(".*READY.*\\n", 1))) {
            container.start();

            // The 'start()' method blocks until the WaitStrategy is satisfied
            // (in this case, until 'READY' appears in the logs).
            assertThat(container.getLogs()).contains("READY");
        }
    }

    @Test
    void lambdaLogConsumerDemo() {
        // withLogConsumer can also take a simple lambda
        Consumer<OutputFrame> logConsumer = frame -> LOGGER.info("Lambda log: {}", frame.getUtf8String());

        try (var container = new GenericContainer<>(DockerImageName.parse("alpine:latest"))
                .withCommand("echo", "Hello from Lambda!")
                .withLogConsumer(logConsumer)) {
            container.start();
            assertThat(container.getLogs()).contains("Hello from Lambda!");
        }
    }
}
