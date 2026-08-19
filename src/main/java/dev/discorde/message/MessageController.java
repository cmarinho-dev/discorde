package dev.discorde.message;

import java.time.Instant;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/v1/channels/{channelId}/messages")
public class MessageController {

    private final MessageService service;

    public MessageController(MessageService service) {
        this.service = service;
    }

    @GetMapping
    List<MessageService.MessageView> list(@PathVariable UUID channelId,
            @RequestParam(defaultValue = "9999-12-31T23:59:59Z") Instant before,
            @RequestParam(defaultValue = "50") @jakarta.validation.constraints.Min(1)
                    @jakarta.validation.constraints.Max(100) int limit,
            @AuthenticationPrincipal Jwt jwt) {
        return service.list(channelId, userId(jwt), before, limit);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    MessageService.MessageView create(@PathVariable UUID channelId,
            @Valid @RequestBody CreateMessageRequest request, @AuthenticationPrincipal Jwt jwt) {
        return service.create(channelId, userId(jwt), request.content());
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    record CreateMessageRequest(@NotBlank @Size(max = 2000) String content) {
    }
}
