package dev.discorde.observability;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

@Component
public class DiscordeMetrics {

    private final Counter publishedMessages;
    private final Counter presenceHeartbeats;

    public DiscordeMetrics(MeterRegistry registry) {
        this.publishedMessages = Counter.builder("discorde.messages.published")
                .description("Total de mensagens publicadas com sucesso")
                .register(registry);
        this.presenceHeartbeats = Counter.builder("discorde.presence.heartbeats")
                .description("Total de heartbeats de presença processados com sucesso")
                .register(registry);
    }

    public void messagePublished() {
        publishedMessages.increment();
    }

    public void presenceHeartbeat() {
        presenceHeartbeats.increment();
    }
}
