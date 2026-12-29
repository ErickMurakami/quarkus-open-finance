package dev.erickmurakami.openfinance.household.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.domain.HouseholdInvitation;
import dev.erickmurakami.openfinance.household.domain.HouseholdInvitationStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class HouseholdInvitationRepository implements PanacheRepositoryBase<HouseholdInvitation, UUID> {

    public Optional<HouseholdInvitation> findByTokenHash(String tokenHash) {
        return find("tokenHash", tokenHash).firstResultOptional();
    }

    public Optional<HouseholdInvitation> findPendingByHouseholdIdAndInvitedEmail(UUID householdId,
            String invitedEmail) {
        return find("household.id = ?1 and invitedEmail = ?2 and status = ?3",
                householdId, invitedEmail, HouseholdInvitationStatus.PENDING).firstResultOptional();
    }

    public List<HouseholdInvitation> listFromHouseholdId(UUID householdId) {
        return find("household.id", householdId).list();
    }
}
