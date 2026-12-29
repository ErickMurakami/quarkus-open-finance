package dev.erickmurakami.openfinance.identity.service;

import java.util.Optional;

import dev.erickmurakami.openfinance.identity.domain.AppUser;
import dev.erickmurakami.openfinance.identity.domain.UserStatus;
import dev.erickmurakami.openfinance.identity.dto.AppUserResponse;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import dev.erickmurakami.openfinance.identity.repository.AppUserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AppUserService {

    @Inject
    AppUserRepository repository;

    public Optional<AppUserResponse> findByGoogleSubject(String googleSubject) {
        return repository.findByGoogleSubject(googleSubject)
                .map(AppUserResponse::fromDomain);
    }

    @Transactional
    public AppUserResponse create(SocialIdentityRequest id) {
        AppUser user = new AppUser(id.sub(), id.email(), id.name(), UserStatus.ACTIVE);
        repository.persist(user);
        return AppUserResponse.fromDomain(user);
    }
}
