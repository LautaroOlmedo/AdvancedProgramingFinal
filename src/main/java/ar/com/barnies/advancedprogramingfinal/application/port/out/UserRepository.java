package ar.com.barnies.advancedprogramingfinal.application.port.out;

import ar.com.barnies.advancedprogramingfinal.domain.model.User;

import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    long count();
}
