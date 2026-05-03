package ar.com.barnies.advancedprogramingfinal.infrastructure.adapter.in.web.dto;

import ar.com.barnies.advancedprogramingfinal.domain.model.Role;

import java.util.UUID;

public record RegisterResponse(UUID id, String username, Role role) {}
