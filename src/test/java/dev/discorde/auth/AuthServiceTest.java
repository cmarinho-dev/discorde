package dev.discorde.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import dev.discorde.common.ConflictException;
import dev.discorde.user.AppUser;
import dev.discorde.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository users;

    @Mock
    private JwtService jwtService;

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(users, new BCryptPasswordEncoder(4), jwtService);
    }

    @Test
    void registersUserWithNormalizedIdentityAndToken() {
        when(users.existsByEmailIgnoreCaseOrUsernameIgnoreCase(any(), any())).thenReturn(false);
        when(users.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.issue(any())).thenReturn(new JwtService.Token("token", Instant.EPOCH));

        var result = service.register(" Alice ", " ALICE@example.com ", "password123");

        assertThat(result.accessToken()).isEqualTo("token");
        assertThat(result.user().username()).isEqualTo("alice");
        assertThat(result.user().email()).isEqualTo("alice@example.com");
    }

    @Test
    void rejectsDuplicateIdentity() {
        when(users.existsByEmailIgnoreCaseOrUsernameIgnoreCase(any(), any())).thenReturn(true);

        assertThatThrownBy(() -> service.register("alice", "alice@example.com", "password123"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void rejectsInvalidPassword() {
        var user = new AppUser("alice", "alice@example.com", new BCryptPasswordEncoder(4).encode("correct"));
        when(users.findByEmailIgnoreCase("alice@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> service.login("alice@example.com", "wrong"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
