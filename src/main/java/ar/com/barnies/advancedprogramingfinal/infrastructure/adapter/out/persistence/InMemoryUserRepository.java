package ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.out.persistence;

import ar.com.barnies.advancedprogramingfinal.application.port.out.UserRepository;
import ar.com.barnies.advancedprogramingfinal.domain.model.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryUserRepository implements UserRepository {

    private final ConcurrentMap<String, User> store = new ConcurrentHashMap<>();

    @Override
    public User save(User user) {
        store.put(user.username(), user);
        return user;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(store.get(username));
    }

    @Override
    public boolean existsByUsername(String username) {
        return store.containsKey(username);
    }

    @Override
    public long count() {
        return store.size();
    }
}
