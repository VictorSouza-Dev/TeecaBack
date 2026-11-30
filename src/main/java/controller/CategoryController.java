package controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.Getter;
import model.bo.category.CategoryBO;
import model.dto.request.category.RequestCreateCategoryJson;
import model.dto.request.category.RequestUpdateCategoryJson;

import java.util.UUID;

@Path("/category")
@RequestScoped
public class CategoryController {

    @Inject
    CategoryBO categoryBO;

    @POST
    @RolesAllowed("admin")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response add(
            @NotNull @Valid RequestCreateCategoryJson request
    ){
        var response = categoryBO.add(request);

        return Response.ok(response).build();
    }

    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll(){
        var response = categoryBO.getAll();

        return Response.ok(response).build();
    }

    @PUT
    @Path("/{publicId}")
    @RolesAllowed("admin")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(
            @PathParam("publicId") UUID publicId,
            @NotNull @Valid RequestUpdateCategoryJson request
    ){
        return Response.ok(categoryBO.update(publicId, request)).build();
    }

    @DELETE
    @Path("/{publicId}")
    @RolesAllowed("admin")
    @Produces(MediaType.APPLICATION_JSON)
    public Response delete(@PathParam("publicId") UUID publicId){
        categoryBO.delete(publicId);

        return Response.noContent().build();
    }
}
