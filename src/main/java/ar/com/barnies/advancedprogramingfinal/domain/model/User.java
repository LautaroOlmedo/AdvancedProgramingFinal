package ar.com.barnies.advancedprogramingfinal.domain.model;

import java.util.Objects;
import java.util.UUID;

public final class User {

    private final UUID id;
    private final String username;
    private final String passwordHash;
    private final Role role;
    private final boolean active;

    public User(UUID id, String username, String passwordHash, Role role, boolean active) {
        this.id = Objects.requireNonNull(id, "id");
        this.username = Objects.requireNonNull(username, "username");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        this.role = Objects.requireNonNull(role, "role");
        this.active = active;
    }

    public UUID id() { return id; }
    public String username() { return username; }
    public String passwordHash() { return passwordHash; }
    public Role role() { return role; }
    public boolean active() { return active; }
}
