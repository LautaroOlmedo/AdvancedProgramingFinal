package ar.com.barnies.advancedprogramingfinal.application.service;

import ar.com.barnies.advancedprogramingfinal.application.port.in.LoginUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.RefreshTokenUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.RegisterUserUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.TokenBundle;
import ar.com.barnies.advancedprogramingfinal.application.port.out.PasswordHasher;
import ar.com.barnies.advancedprogramingfinal.application.port.out.TokenProvider;
import ar.com.barnies.advancedprogramingfinal.application.port.out.UserRepository;
import ar.com.barnies.advancedprogramingfinal.domain.exception.InvalidCredentialsException;
import ar.com.barnies.advancedprogramingfinal.domain.exception.InvalidTokenException;
import ar.com.barnies.advancedprogramingfinal.domain.exception.UserAlreadyExistsException;
import ar.com.barnies.advancedprogramingfinal.domain.model.Role;
import ar.com.barnies.advancedprogramingfinal.domain.model.User;

import java.util.UUID;

public class AuthService implements RegisterUserUseCase, LoginUseCase, RefreshTokenUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;

    public AuthService(UserRepository userRepository,
                       PasswordHasher passwordHasher,
                       TokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public User register(String username, String rawPassword, Role role) {
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException(username);
        }
        User user = new User(
                UUID.randomUUID(),
                username,
                passwordHasher.hash(rawPassword),
                role,
                true
        );
        return userRepository.save(user);
    }

    @Override
    public TokenBundle login(String username, String rawPassword) {
        User user = userRepository.findByUsername(username)
                .filter(User::active)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordHasher.matches(rawPassword, user.passwordHash())) {
            throw new InvalidCredentialsException();
        }
        return issueBundle(user);
    }

    @Override
    public TokenBundle refresh(String refreshToken) {
        String username = tokenProvider.consumeRefreshToken(refreshToken);
        User user = userRepository.findByUsername(username)
                .filter(User::active)
                .orElseThrow(() -> new InvalidTokenException("Token subject is not a valid user"));
        return issueBundle(user);
    }

    private TokenBundle issueBundle(User user) {
        String access = tokenProvider.issueAccessToken(user.username(), user.role());
        String refresh = tokenProvider.issueRefreshToken(user.username());
        return new TokenBundle(access, refresh, tokenProvider.accessTokenTtlSeconds());
    }
}
