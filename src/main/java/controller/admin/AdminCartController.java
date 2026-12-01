package controller.admin;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.admin.AdminCartBO;

import java.util.UUID;

@Path("/admin/carts")
@RequestScoped
@RolesAllowed("admin")
public class AdminCartController {

    @Inject
    AdminCartBO adminCartBO;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(adminCartBO.findAll()).build();
    }

    @GET
    @Path("/{publicId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("publicId") UUID publicId) {
        return Response.ok(adminCartBO.findByPublicId(publicId)).build();
    }
}
