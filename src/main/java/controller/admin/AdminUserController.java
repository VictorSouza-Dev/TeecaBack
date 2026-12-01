package controller.admin;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.admin.AdminUserBO;
import model.dto.request.user.RequestAdminCreateUserJson;
import model.dto.request.user.RequestUpdateUserStatusJson;

import java.util.UUID;

@Path("/admin/users")
@RequestScoped
@RolesAllowed("admin")
public class AdminUserController {

    @Inject
    AdminUserBO adminUserBO;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(adminUserBO.findAll()).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(@NotNull @Valid RequestAdminCreateUserJson request) {
        var response = adminUserBO.create(request);

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @GET
    @Path("/{publicId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("publicId") UUID publicId) {
        return Response.ok(adminUserBO.findByPublicId(publicId)).build();
    }

    @PATCH
    @Path("/{publicId}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateStatus(
            @PathParam("publicId") UUID publicId,
            @NotNull @Valid RequestUpdateUserStatusJson request
    ) {
        return Response.ok(adminUserBO.updateStatus(publicId, request.active())).build();
    }
}
