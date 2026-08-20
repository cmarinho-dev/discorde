package dev.discorde.observability;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

class DiscordeMetricsTest {

    @Test
    void recordsDomainCountersWithoutHighCardinalityTags() {
        var registry = new SimpleMeterRegistry();
        var metrics = new DiscordeMetrics(registry);

        metrics.messagePublished();
        metrics.presenceHeartbeat();
        metrics.presenceHeartbeat();

        assertThat(registry.counter("discorde.messages.published").count()).isEqualTo(1);
        assertThat(registry.counter("discorde.presence.heartbeats").count()).isEqualTo(2);
        assertThat(registry.getMeters()).allMatch(meter -> meter.getId().getTags().isEmpty());
    }
}
