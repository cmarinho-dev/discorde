package dev.discorde.presence;

import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/servers/{serverId}/presence")
public class PresenceController {

    private final PresenceService service;

    public PresenceController(PresenceService service) {
        this.service = service;
    }

    @PostMapping("/heartbeat")
    PresenceService.PresenceView heartbeat(@PathVariable UUID serverId,
            @AuthenticationPrincipal Jwt jwt) {
        return service.heartbeat(serverId, UUID.fromString(jwt.getSubject()));
    }
}
