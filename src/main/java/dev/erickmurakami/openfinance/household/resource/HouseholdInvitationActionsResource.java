package dev.erickmurakami.openfinance.household.resource;

import java.util.UUID;

import org.eclipse.microprofile.jwt.JsonWebToken;

import dev.erickmurakami.openfinance.household.dto.HouseholdInvitationTokenRequest;
import dev.erickmurakami.openfinance.household.service.HouseholdInvitationService;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import dev.erickmurakami.openfinance.identity.dto.SocialLoginResponse;
import io.quarkus.oidc.IdToken;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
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
    @IdToken
    JsonWebToken jwt;

    @Inject
    HouseholdInvitationService service;

    @DELETE
    @Path("/revoke/{invitationId}")
    public Response revoke(@PathParam("invitationId") UUID invitationId) {
        service.revoke(identity, invitationId);
        return Response.noContent().build();
    }

    @POST
    @Path("/accept")
    public SocialLoginResponse accept(@Valid HouseholdInvitationTokenRequest request) {
        return service.accept(identity(), request.token());
    }

    @POST
    @Path("/reject")
    public Response reject(@Valid HouseholdInvitationTokenRequest request) {
        service.reject(identity(), request.token());
        return Response.noContent().build();
    }

    private SocialIdentityRequest identity() {
        return new SocialIdentityRequest(
                jwt.getSubject(),
                jwt.getClaim("email"),
                jwt.getClaim("name"),
                Boolean.TRUE.equals(jwt.getClaim("email_verified")));
    }
}
