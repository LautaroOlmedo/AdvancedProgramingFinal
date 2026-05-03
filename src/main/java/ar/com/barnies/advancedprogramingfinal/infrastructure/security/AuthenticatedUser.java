package ar.com.barnies.advancedprogramingfinal.infrastructure.security;

import ar.com.barnies.advancedprogramingfinal.domain.model.Role;

public record AuthenticatedUser(String username, Role role) {}
