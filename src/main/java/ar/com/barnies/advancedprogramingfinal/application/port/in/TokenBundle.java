package ar.com.barnies.advancedprogramingfinal.application.port.in;

public record TokenBundle(String accessToken, String refreshToken, long accessTokenTtlSeconds) {}
