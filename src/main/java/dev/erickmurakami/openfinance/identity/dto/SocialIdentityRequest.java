package dev.erickmurakami.openfinance.identity.dto;

public record SocialIdentityRequest(
        String sub,
        String email,
        String name,
        boolean emailVerified) {
}
