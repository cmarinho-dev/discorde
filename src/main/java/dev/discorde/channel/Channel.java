package dev.discorde.channel;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "channels")
public class Channel {

    @Id
    private UUID id;

    @Column(name = "server_id", nullable = false)
    private UUID serverId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Channel() {
    }

    public Channel(UUID serverId, String name) {
        this.id = UUID.randomUUID();
        this.serverId = serverId;
        this.name = normalize(name);
        this.createdAt = Instant.now();
    }

    private String normalize(String value) {
        return value.strip().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9-]+", "-")
                .replaceAll("(^-+|-+$)", "");
    }

    public UUID getId() { return id; }
    public UUID getServerId() { return serverId; }
    public String getName() { return name; }
    public Instant getCreatedAt() { return createdAt; }
}
