package controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.ItemBO;
import model.dto.request.item.RequestItemJson;
import model.dto.response.item.ResponseItemJson;

import java.util.List;
import java.util.UUID;

@Path("/item")
public class ItemController {

    @Inject
    ItemBO itemBO;


    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    //@RolesAllowed("admin")
    public Response add(
            @BeanParam @Valid RequestItemJson request
    ) {
        var response = itemBO.add(request);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @GET
    @Path("/getall")
    public Response listAll() {
        List<ResponseItemJson> items = itemBO.listAll();
        return Response.ok(items).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        ResponseItemJson item = itemBO.findById(id);
        return Response.ok(item).build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response update(
            @PathParam("id") Long id,
            @BeanParam @Valid RequestItemJson request
    ) {

        ResponseItemJson updatedItem = itemBO.update(id, request);
        return Response.ok(updatedItem).build();
    }

    @DELETE
    @RolesAllowed("admin")
    @Path("/{id}")
    public Response delete(@PathParam("id") UUID publicId) {
        itemBO.delete(publicId);
        return Response.noContent().build();
    }
}