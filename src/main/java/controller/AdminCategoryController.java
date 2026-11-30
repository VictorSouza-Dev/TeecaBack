package controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.category.CategoryBO;

import java.util.UUID;

@Path("/admin/categories")
@RequestScoped
@RolesAllowed("admin")
public class AdminCategoryController {

    @Inject
    CategoryBO categoryBO;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(categoryBO.getAllWithProductCount()).build();
    }

    @GET
    @Path("/{publicId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("publicId") UUID publicId) {
        return Response.ok(categoryBO.getWithProducts(publicId)).build();
    }
}
