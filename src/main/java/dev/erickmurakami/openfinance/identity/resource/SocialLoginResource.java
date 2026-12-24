package dev.erickmurakami.openfinance.identity.resource;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;

import dev.erickmurakami.openfinance.household.dto.HouseholdRequest;
import dev.erickmurakami.openfinance.identity.dto.SocialIdentityRequest;
import dev.erickmurakami.openfinance.identity.dto.SocialLoginResponse;
import dev.erickmurakami.openfinance.identity.service.SocialLoginService;
import io.quarkus.oidc.IdToken;
import io.quarkus.oidc.OidcSession;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.Path;

@Path("/auth")
@Authenticated
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SocialLoginResource {

    @Inject
    @IdToken
    JsonWebToken jwt;

    @Inject
    OidcSession session;

    @Inject
    SocialLoginService service;

    @POST
    @Path("/login")
    @RequestBody(required = false)
    public SocialLoginResponse login(@Valid HouseholdRequest request){
        SocialIdentityRequest id = new SocialIdentityRequest(
           jwt.getSubject(),
           jwt.getClaim("email"),
           jwt.getClaim("name"),
           Boolean.TRUE.equals(jwt.getClaim("email_verified")));

        return service.login(id, request);
    }

    @POST
    @Path("/logout")
    public Response logoout(){
        session.logout().await().indefinitely();
        return Response.noContent().build();
    }
}
