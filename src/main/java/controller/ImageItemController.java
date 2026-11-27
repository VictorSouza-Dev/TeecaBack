package controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import model.bo.ProductBO;

import java.util.UUID;

@Path("/imageitem")
public class ImageItemController {

    @Inject
    ProductBO itemBO;

    @GET
    @Path("/{id}")
    public Response getImageItem(
            @PathParam("id") UUID id
    ) {
        var response = itemBO.getImage(id);

        return Response.ok(response.file())
                .type(response.mimeType())
                .build();
    }
}
