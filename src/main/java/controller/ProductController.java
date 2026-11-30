package controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.ProductBO;
import model.dto.request.product.RequestProductJson;
import model.dto.response.product.ResponseProductJson;

import java.util.List;
import java.util.UUID;

@Path("/product")
public class ProductController {

    @Inject
    ProductBO itemBO;


    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed("admin")
    public Response add(
            @BeanParam @Valid RequestProductJson request
    ) {
        var response = itemBO.add(request);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listAll() {
        List<ResponseProductJson> items = itemBO.findAll();
        return Response.ok(items).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") UUID id) {
        ResponseProductJson item = itemBO.findByPublicId(id);
        return Response.ok(item).build();
    }

    @PUT
    @RolesAllowed("admin")
    @Path("/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response update(
            @PathParam("id") UUID id,
            @BeanParam @Valid RequestProductJson request
    ) {

        var response = itemBO.update(id, request);
        return Response.ok(response).build();
    }

    @DELETE
    @RolesAllowed("admin")
    @Path("/{id}")
    public Response delete(@PathParam("id") UUID publicId) {
        itemBO.delete(publicId);
        return Response.noContent().build();
    }
}