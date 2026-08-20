package dev.discorde.presence;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import dev.discorde.server.ServerService;
import dev.discorde.observability.DiscordeMetrics;

@Service
public class PresenceService {

    private final StringRedisTemplate redis;
    private final ServerService servers;
    private final SimpMessagingTemplate messaging;
    private final Duration ttl;
    private final DiscordeMetrics metrics;

    public PresenceService(StringRedisTemplate redis, ServerService servers,
            SimpMessagingTemplate messaging, @Value("${discorde.presence.ttl}") Duration ttl,
            DiscordeMetrics metrics) {
        this.redis = redis;
        this.servers = servers;
        this.messaging = messaging;
        this.ttl = ttl;
        this.metrics = metrics;
    }

    public PresenceView heartbeat(UUID serverId, UUID userId) {
        servers.requireMember(serverId, userId);
        var now = Instant.now();
        redis.opsForValue().set(key(serverId, userId), now.toString(), ttl);
        var presence = new PresenceView(userId, "online", now);
        messaging.convertAndSend("/topic/servers/" + serverId + "/presence",
                new PresenceEvent("presence.updated", 1, now, presence));
        metrics.presenceHeartbeat();
        return presence;
    }

    private String key(UUID serverId, UUID userId) {
        return "presence:" + serverId + ":" + userId;
    }

    public record PresenceView(UUID userId, String status, Instant lastSeenAt) {
    }

    public record PresenceEvent(String event, int version, Instant occurredAt, PresenceView data) {
    }
}
