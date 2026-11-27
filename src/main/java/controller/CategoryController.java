package controller;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.Getter;
import model.bo.category.CategoryBO;
import model.dto.request.category.RequestCreateCategoryJson;

@Path("/category")
@RequestScoped
public class CategoryController {

    @Inject
    CategoryBO categoryBO;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response add(
            @Valid RequestCreateCategoryJson request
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
}
