package ar.com.barnies.advancedprogramingfinal.application.port.in;

public interface RefreshTokenUseCase {
    TokenBundle refresh(String refreshToken);
}
