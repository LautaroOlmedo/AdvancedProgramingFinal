package ar.com.barnies.advancedprogramingfinal.application.port.in;

public interface LoginUseCase {
    TokenBundle login(String username, String rawPassword);
}
