package dev.erickmurakami.openfinance.household.resource;

import java.util.UUID;

import dev.erickmurakami.openfinance.household.service.HouseholdInvitationService;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

@Path("/households-invitations")
@Authenticated
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HouseholdInvitationActionsResource {

    @Inject
    SecurityIdentity identity;

    @Inject
    HouseholdInvitationService service;

    @DELETE
    @Path("/revoke/{invitationId}")
    public Response revoke(@PathParam("invitationId") UUID invitationId) {
        service.revoke(identity, invitationId);
        return Response.noContent().build();
    }
}
