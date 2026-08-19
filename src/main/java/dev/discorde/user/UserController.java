package dev.discorde.user;

import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.discorde.common.NotFoundException;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserRepository users;

    public UserController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/me")
    UserView me(@org.springframework.security.core.annotation.AuthenticationPrincipal Jwt jwt) {
        var user = users.findById(UUID.fromString(jwt.getSubject()))
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado."));
        return new UserView(user.getId(), user.getUsername(), user.getEmail(), user.getCreatedAt());
    }

    record UserView(UUID id, String username, String email, java.time.Instant createdAt) {
    }
}
