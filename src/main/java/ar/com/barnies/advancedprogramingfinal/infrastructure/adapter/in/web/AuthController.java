package ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web;

import ar.com.barnies.advancedprogramingfinal.application.port.in.LoginUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.RefreshTokenUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.RegisterUserUseCase;
import ar.com.barnies.advancedprogramingfinal.application.port.in.TokenBundle;
import ar.com.barnies.advancedprogramingfinal.domain.model.Role;
import ar.com.barnies.advancedprogramingfinal.domain.model.User;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto.LoginRequest;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto.RefreshRequest;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto.RegisterRequest;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto.RegisterResponse;
import ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto.TokenResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegisterUserUseCase registerUser;
    private final LoginUseCase login;
    private final RefreshTokenUseCase refreshToken;

    public AuthController(RegisterUserUseCase registerUser,
                          LoginUseCase login,
                          RefreshTokenUseCase refreshToken) {
        this.registerUser = registerUser;
        this.login = login;
        this.refreshToken = refreshToken;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = registerUser.register(request.username(), request.password(), Role.USER);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RegisterResponse(user.id(), user.username(), user.role()));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        TokenBundle bundle = login.login(request.username(), request.password());
        return TokenResponse.bearer(bundle.accessToken(), bundle.refreshToken(), bundle.accessTokenTtlSeconds());
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        TokenBundle bundle = refreshToken.refresh(request.refreshToken());
        return TokenResponse.bearer(bundle.accessToken(), bundle.refreshToken(), bundle.accessTokenTtlSeconds());
    }
}
