package dev.erickmurakami.openfinance.household.resource;

import java.util.List;
import java.util.UUID;

import dev.erickmurakami.openfinance.household.dto.HouseholdMemberResponse;
import dev.erickmurakami.openfinance.household.service.HouseholdMemberService;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/household-members")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HouseholdMemberResource {

    @Inject
    SecurityIdentity identity;

    @Inject
    HouseholdMemberService service;

    @GET
    @Path("/{householdId}")
    public List<HouseholdMemberResponse> listMembers(@PathParam("householdId") UUID householdId){
        return service.listMembers(identity, householdId);
    }
	
}