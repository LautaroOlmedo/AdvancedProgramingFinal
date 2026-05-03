package ar.com.barnies.advancedprogramingfinal.application.service;

import ar.com.barnies.advancedprogramingfinal.application.port.in.TokenBundle;
import ar.com.barnies.advancedprogramingfinal.application.port.out.PasswordHasher;
import ar.com.barnies.advancedprogramingfinal.application.port.out.TokenProvider;
import ar.com.barnies.advancedprogramingfinal.domain.exception.InvalidCredentialsException;
import ar.com.barnies.advancedprogramingfinal.domain.exception.InvalidTokenException;
import ar.com.barnies.advancedprogramingfinal.domain.exception.UserAlreadyExistsException;
import ar.com.barnies.advancedprogramingfinal.domain.model.Role;
import ar.com.barnies.advancedprogramingfinal.domain.model.User;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.out.persistence.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {

    private InMemoryUserRepository userRepo;
    private FakeHasher hasher;
    private FakeTokenProvider tokens;
    private AuthService service;

    @BeforeEach
    void setUp() {
        userRepo = new InMemoryUserRepository();
        hasher = new FakeHasher();
        tokens = new FakeTokenProvider();
        service = new AuthService(userRepo, hasher, tokens);
    }

    @Test
    void registerHashesPassword() {
        User user = service.register("alice", "password1", Role.USER);

        assertNotNull(user.id());
        assertEquals("alice", user.username());
        assertEquals("HASH:password1", user.passwordHash());
        assertEquals(Role.USER, user.role());
    }

    @Test
    void registerRejectsDuplicate() {
        service.register("alice", "password1", Role.USER);
        assertThrows(UserAlreadyExistsException.class,
                () -> service.register("alice", "password2", Role.USER));
    }

    @Test
    void loginFailsOnUnknownUser() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login("ghost", "whatever"));
    }

    @Test
    void loginFailsOnBadPassword() {
        service.register("alice", "password1", Role.USER);
        assertThrows(InvalidCredentialsException.class,
                () -> service.login("alice", "wrong"));
    }

    @Test
    void loginIssuesTokens() {
        service.register("alice", "password1", Role.USER);

        TokenBundle bundle = service.login("alice", "password1");

        assertNotNull(bundle.accessToken());
        assertNotNull(bundle.refreshToken());
        assertEquals(900, bundle.accessTokenTtlSeconds());
    }

    @Test
    void refreshRotatesAndInvalidatesOldRefresh() {
        service.register("alice", "password1", Role.USER);
        TokenBundle initial = service.login("alice", "password1");

        TokenBundle refreshed = service.refresh(initial.refreshToken());

        assertNotEquals(initial.refreshToken(), refreshed.refreshToken());
        assertThrows(InvalidTokenException.class, () -> service.refresh(initial.refreshToken()));
    }

    private static final class FakeHasher implements PasswordHasher {
        @Override public String hash(String raw) { return "HASH:" + raw; }
        @Override public boolean matches(String raw, String hash) { return hash.equals("HASH:" + raw); }
    }

    private static final class FakeTokenProvider implements TokenProvider {
        private final Map<String, String> issuedRefresh = new HashMap<>();
        private long counter;

        @Override public String issueAccessToken(String username, Role role) {
            return "access-" + username + "-" + role + "-" + (++counter);
        }
        @Override public String issueRefreshToken(String username) {
            String token = "refresh-" + username + "-" + UUID.randomUUID();
            issuedRefresh.put(token, username);
            return token;
        }
        @Override public long accessTokenTtlSeconds() { return 900L; }
        @Override public AccessClaims parseAccessToken(String token) {
            throw new UnsupportedOperationException();
        }
        @Override public String consumeRefreshToken(String token) {
            String username = issuedRefresh.remove(token);
            if (username == null) {
                throw new InvalidTokenException("revoked");
            }
            return username;
        }
    }
}
