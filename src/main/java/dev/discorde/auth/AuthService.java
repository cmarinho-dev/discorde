package dev.discorde.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.discorde.common.ConflictException;
import dev.discorde.user.AppUser;
import dev.discorde.user.UserRepository;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResult register(String username, String email, String password) {
        if (users.existsByEmailIgnoreCaseOrUsernameIgnoreCase(email, username)) {
            throw new ConflictException("E-mail ou nome de usuário já está em uso.");
        }
        var user = users.save(new AppUser(username, email, passwordEncoder.encode(password)));
        return result(user);
    }

    @Transactional(readOnly = true)
    public AuthResult login(String email, String password) {
        var user = users.findByEmailIgnoreCase(email)
                .filter(found -> passwordEncoder.matches(password, found.getPasswordHash()))
                .orElseThrow(() -> new InvalidCredentialsException("Credenciais inválidas."));
        return result(user);
    }

    private AuthResult result(AppUser user) {
        var token = jwtService.issue(user);
        return new AuthResult(token.accessToken(), token.expiresAt(),
                new UserView(user.getId().toString(), user.getUsername(), user.getEmail()));
    }

    public record AuthResult(String accessToken, java.time.Instant expiresAt, UserView user) {
    }

    public record UserView(String id, String username, String email) {
    }
}
