package dev.discorde.message;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.discorde.channel.ChannelRepository;
import dev.discorde.common.NotFoundException;
import dev.discorde.observability.DiscordeMetrics;
import dev.discorde.server.ServerService;
import dev.discorde.user.UserRepository;

@Service
public class MessageService {

    private final MessageRepository messages;
    private final ChannelRepository channels;
    private final UserRepository users;
    private final ServerService serverService;
    private final SimpMessagingTemplate messaging;
    private final DiscordeMetrics metrics;

    public MessageService(MessageRepository messages, ChannelRepository channels,
            UserRepository users, ServerService serverService, SimpMessagingTemplate messaging,
            DiscordeMetrics metrics) {
        this.messages = messages;
        this.channels = channels;
        this.users = users;
        this.serverService = serverService;
        this.messaging = messaging;
        this.metrics = metrics;
    }

    @Transactional(readOnly = true)
    public List<MessageView> list(UUID channelId, UUID userId, Instant before, int limit) {
        var channel = channels.findById(channelId)
                .orElseThrow(() -> new NotFoundException("Canal não encontrado."));
        serverService.requireMember(channel.getServerId(), userId);
        return messages.findAllByChannelIdAndCreatedAtLessThanOrderByCreatedAtDescIdDesc(
                channelId, before, PageRequest.of(0, limit)).stream().map(this::view).toList();
    }

    @Transactional
    public MessageView create(UUID channelId, UUID authorId, String content) {
        var channel = channels.findById(channelId)
                .orElseThrow(() -> new NotFoundException("Canal não encontrado."));
        serverService.requireMember(channel.getServerId(), authorId);
        var saved = messages.save(new Message(channelId, authorId, content));
        var view = view(saved);
        messaging.convertAndSend("/topic/channels/" + channelId,
                new MessageEvent("message.created", 1, Instant.now(), view));
        metrics.messagePublished();
        return view;
    }

    private MessageView view(Message message) {
        var author = users.findById(message.getAuthorId())
                .orElseThrow(() -> new NotFoundException("Autor não encontrado."));
        return new MessageView(message.getId(), message.getChannelId(), message.getAuthorId(),
                author.getUsername(), message.getContent(), message.getCreatedAt());
    }

    public record MessageView(UUID id, UUID channelId, UUID authorId, String authorUsername,
            String content, Instant createdAt) {
    }

    public record MessageEvent(String event, int version, Instant occurredAt, MessageView data) {
    }
}
