package dev.discorde.server;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.discorde.channel.Channel;
import dev.discorde.channel.ChannelRepository;
import dev.discorde.common.ConflictException;
import dev.discorde.common.ForbiddenException;
import dev.discorde.common.NotFoundException;
import dev.discorde.user.UserRepository;

@Service
public class ServerService {

    private final ServerRepository servers;
    private final MembershipRepository memberships;
    private final ChannelRepository channels;
    private final UserRepository users;

    public ServerService(ServerRepository servers, MembershipRepository memberships,
            ChannelRepository channels, UserRepository users) {
        this.servers = servers;
        this.memberships = memberships;
        this.channels = channels;
        this.users = users;
    }

    @Transactional
    public ServerView create(String name, UUID ownerId) {
        var server = servers.save(new CommunityServer(name, ownerId));
        memberships.save(new Membership(server.getId(), ownerId));
        channels.save(new Channel(server.getId(), "geral"));
        return view(server);
    }

    @Transactional(readOnly = true)
    public List<ServerView> list(UUID userId) {
        return servers.findAllForUser(userId).stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public ServerDetail detail(UUID serverId, UUID userId) {
        requireMember(serverId, userId);
        var server = find(serverId);
        var channelViews = channels.findAllByServerIdOrderByName(serverId).stream()
                .map(channel -> new ChannelView(channel.getId(), channel.getName()))
                .toList();
        return new ServerDetail(server.getId(), server.getName(), server.getOwnerId(), channelViews);
    }

    @Transactional
    public ChannelView createChannel(UUID serverId, String name, UUID userId) {
        var server = find(serverId);
        if (!server.getOwnerId().equals(userId)) {
            throw new ForbiddenException("Apenas o proprietário pode criar canais.");
        }
        var candidate = new Channel(serverId, name);
        if (candidate.getName().isBlank()) {
            throw new ConflictException("O nome do canal precisa conter letras ou números.");
        }
        if (channels.existsByServerIdAndName(serverId, candidate.getName())) {
            throw new ConflictException("Já existe um canal com esse nome.");
        }
        var saved = channels.save(candidate);
        return new ChannelView(saved.getId(), saved.getName());
    }

    @Transactional
    public void addMember(UUID serverId, String email, UUID ownerId) {
        var server = find(serverId);
        if (!server.getOwnerId().equals(ownerId)) {
            throw new ForbiddenException("Apenas o proprietário pode adicionar membros.");
        }
        var user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado."));
        if (memberships.existsByServerIdAndUserId(serverId, user.getId())) {
            throw new ConflictException("O usuário já participa deste servidor.");
        }
        memberships.save(new Membership(serverId, user.getId()));
    }

    public void requireMember(UUID serverId, UUID userId) {
        if (!memberships.existsByServerIdAndUserId(serverId, userId)) {
            throw new ForbiddenException("Você não participa deste servidor.");
        }
    }

    private CommunityServer find(UUID id) {
        return servers.findById(id).orElseThrow(() -> new NotFoundException("Servidor não encontrado."));
    }

    private ServerView view(CommunityServer server) {
        return new ServerView(server.getId(), server.getName(), server.getOwnerId(), server.getCreatedAt());
    }

    public record ServerView(UUID id, String name, UUID ownerId, java.time.Instant createdAt) {
    }

    public record ServerDetail(UUID id, String name, UUID ownerId, List<ChannelView> channels) {
    }

    public record ChannelView(UUID id, String name) {
    }
}
