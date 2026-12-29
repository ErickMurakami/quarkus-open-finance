package dev.erickmurakami.openfinance.identity.repository;

import java.util.Optional;
import java.util.UUID;

import dev.erickmurakami.openfinance.identity.domain.AppUser;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AppUserRepository implements PanacheRepositoryBase<AppUser, UUID> {

    public Optional<AppUser> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }

    public Optional<AppUser> findByGoogleSubject(String googleSubject) {
        return find("googleSubject", googleSubject).firstResultOptional();
    }

    public boolean existsByEmail(String email) {
        return count("email", email) > 0;
    }

    public boolean existsByGoogleSubject(String googleSubject) {
        return count("googleSubject", googleSubject) > 0;
    }
}
