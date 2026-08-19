package dev.discorde.config;

import java.util.UUID;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import dev.discorde.channel.ChannelRepository;
import dev.discorde.common.NotFoundException;
import dev.discorde.server.ServerService;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private static final String BEARER = "Bearer ";
    private final JwtDecoder decoder;
    private final ChannelRepository channels;
    private final ServerService servers;

    public WebSocketAuthInterceptor(JwtDecoder decoder, ChannelRepository channels, ServerService servers) {
        this.decoder = decoder;
        this.channels = channels;
        this.servers = servers;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var accessor = StompHeaderAccessor.wrap(message);
        if (accessor.getCommand() == null) {
            return message;
        }
        if (SimpMessageType.CONNECT.equals(accessor.getMessageType())) {
            authenticate(accessor);
        } else if (SimpMessageType.SUBSCRIBE.equals(accessor.getMessageType())) {
            authorizeSubscription(accessor);
        }
        return message;
    }

    private void authenticate(StompHeaderAccessor accessor) {
        var authorization = accessor.getFirstNativeHeader("Authorization");
        if (authorization == null || !authorization.startsWith(BEARER)) {
            throw new BadCredentialsException("Token WebSocket ausente.");
        }
        try {
            accessor.setUser(new JwtAuthenticationToken(decoder.decode(authorization.substring(BEARER.length()))));
        } catch (JwtException exception) {
            throw new BadCredentialsException("Token WebSocket inválido.", exception);
        }
    }

    private void authorizeSubscription(StompHeaderAccessor accessor) {
        if (!(accessor.getUser() instanceof JwtAuthenticationToken authentication)) {
            throw new BadCredentialsException("Conexão WebSocket não autenticada.");
        }
        var destination = accessor.getDestination();
        var userId = UUID.fromString(authentication.getToken().getSubject());
        if (destination != null && destination.startsWith("/topic/channels/")) {
            var channelId = UUID.fromString(destination.substring("/topic/channels/".length()));
            var serverId = channels.findById(channelId)
                    .orElseThrow(() -> new NotFoundException("Canal não encontrado."))
                    .getServerId();
            servers.requireMember(serverId, userId);
        } else if (destination != null && destination.startsWith("/topic/servers/")
                && destination.endsWith("/presence")) {
            var id = destination.substring("/topic/servers/".length(),
                    destination.length() - "/presence".length());
            servers.requireMember(UUID.fromString(id), userId);
        } else {
            throw new BadCredentialsException("Destino WebSocket não permitido.");
        }
    }
}
