package controller;

import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.FavoriteBO;

import java.util.UUID;

@Path("/favorite")
@RequestScoped
@Authenticated
public class FavoriteController {

    @Inject
    FavoriteBO favoriteBO;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMyFavorites() {
        return Response.ok(favoriteBO.getMyFavorites()).build();
    }

    @GET
    @Path("/ids")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMyFavoriteIds() {
        return Response.ok(favoriteBO.getMyFavoriteIds()).build();
    }

    @POST
    @Path("/{productId}")
    public Response add(@PathParam("productId") UUID productId) {
        favoriteBO.add(productId);

        return Response.noContent().build();
    }

    @DELETE
    @Path("/{productId}")
    public Response remove(@PathParam("productId") UUID productId) {
        favoriteBO.remove(productId);

        return Response.noContent().build();
    }
}
