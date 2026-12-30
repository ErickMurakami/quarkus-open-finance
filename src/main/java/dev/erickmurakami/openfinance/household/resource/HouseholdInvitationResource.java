package dev.erickmurakami.openfinance.household.resource;

import java.util.List;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.dto.CreateHouseholdInvitationRequest;
import dev.erickmurakami.openfinance.household.dto.HouseholdInvitationResponse;
import dev.erickmurakami.openfinance.household.service.HouseholdInvitationService;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/households/{householdId}/invitations")
@Authenticated
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HouseholdInvitationResource {

    @Inject
    SecurityIdentity identity;

    @Inject
    HouseholdInvitationService service;

    @POST
    public HouseholdInvitationResponse create(@Valid CreateHouseholdInvitationRequest request,
            @PathParam("householdId") UUID householdId) {
        return service.create(identity, householdId, request);
    }

    @GET
    public List<HouseholdInvitationResponse> listAllInvitations(@PathParam("householdId") UUID householdId) {
        return service.list(identity, householdId);
    }

}
