package ar.com.barnies.advancedprogramingfinal.application.port.in;

import ar.com.barnies.advancedprogramingfinal.domain.model.Role;
import ar.com.barnies.advancedprogramingfinal.domain.model.User;

public interface RegisterUserUseCase {
    User register(String username, String rawPassword, Role role);
}
