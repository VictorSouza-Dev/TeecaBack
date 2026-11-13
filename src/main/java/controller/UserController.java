package controller;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.UserBO;
import model.dto.user.request.RequestRegisterUserJson;

@Path("/user")
public class UserController {

    @Inject
    UserBO userBO;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addUser(@Valid RequestRegisterUserJson user) {
        var result = userBO.add(user);

        return Response.status(201).entity(result).build();
    }

    @GET
    @Path("/me")
    @Produces(MediaType.APPLICATION_JSON)
    @Authenticated
    public Response getUser() {
        var result = userBO.getUserProfile();

        return Response.status(200).entity(result).build();
    }

    @POST
    @Path("/admin/create")
    //@RolesAllowed("ADMIN")
    public Response createAdmin(
            @Valid RequestRegisterUserJson request
    ){
        var response = userBO.addAdmin(request);

        return Response.status(200).entity(response).build();
    }
}
