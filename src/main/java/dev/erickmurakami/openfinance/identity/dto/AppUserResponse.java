package dev.erickmurakami.openfinance.identity.dto;

import java.util.UUID;

import dev.erickmurakami.openfinance.identity.domain.AppUser;
import dev.erickmurakami.openfinance.identity.domain.UserStatus;

public record AppUserResponse(
        UUID id,
        String email,
        String name,
        UserStatus status) {
    public static AppUserResponse fromDomain(AppUser user) {
        return new AppUserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getStatus());
    }
}
