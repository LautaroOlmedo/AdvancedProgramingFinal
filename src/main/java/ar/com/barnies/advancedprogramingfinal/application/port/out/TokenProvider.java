package ar.com.barnies.advancedprogramingfinal.application.port.out;

import ar.com.barnies.advancedprogramingfinal.domain.model.Role;

public interface TokenProvider {

    String issueAccessToken(String username, Role role);

    String issueRefreshToken(String username);

    long accessTokenTtlSeconds();

    AccessClaims parseAccessToken(String token);

    String consumeRefreshToken(String token);

    record AccessClaims(String username, Role role) {}
}
