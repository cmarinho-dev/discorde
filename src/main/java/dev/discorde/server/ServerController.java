package dev.discorde.server;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/v1/servers")
public class ServerController {

    private final ServerService service;

    public ServerController(ServerService service) {
        this.service = service;
    }

    @GetMapping
    List<ServerService.ServerView> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(userId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ServerService.ServerView create(@Valid @RequestBody CreateServerRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return service.create(request.name(), userId(jwt));
    }

    @GetMapping("/{serverId}")
    ServerService.ServerDetail detail(@PathVariable UUID serverId, @AuthenticationPrincipal Jwt jwt) {
        return service.detail(serverId, userId(jwt));
    }

    @PostMapping("/{serverId}/channels")
    @ResponseStatus(HttpStatus.CREATED)
    ServerService.ChannelView createChannel(@PathVariable UUID serverId,
            @Valid @RequestBody CreateChannelRequest request, @AuthenticationPrincipal Jwt jwt) {
        return service.createChannel(serverId, request.name(), userId(jwt));
    }

    @PostMapping("/{serverId}/members")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void addMember(@PathVariable UUID serverId, @Valid @RequestBody AddMemberRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        service.addMember(serverId, request.email(), userId(jwt));
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    record CreateServerRequest(@NotBlank @Size(max = 100) String name) {
    }

    record CreateChannelRequest(@NotBlank @Size(max = 100) String name) {
    }

    record AddMemberRequest(@NotBlank @Email String email) {
    }
}
