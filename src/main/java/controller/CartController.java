package controller;

import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.CartBO;
import model.dto.request.cart.RequestAddProductCartJson;
import model.dto.request.cart.RequestCreateCartJson;
import model.dto.request.cart.RequestUpdateCartJson;
import model.dto.request.cart.RequestUpdateCartProductJson;

import java.util.UUID;

@Path("/cart")
@RequestScoped
@Authenticated
public class CartController {

    @Inject
    CartBO cartBO;

    @GET
    @Path("/me")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMyCarts() {
        var response = cartBO.getMyCarts();

        return Response.ok(response).build();
    }

    @GET
    @Path("/{publicId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("publicId") UUID publicId) {
        var response = cartBO.getById(publicId);

        return Response.ok(response).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addCart(
            @Valid RequestCreateCartJson request
    ) {
        var response = cartBO.create(request);

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @PUT
    @Path("/{publicId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(
            @PathParam("publicId") UUID publicId,
            @Valid RequestUpdateCartJson request
    ) {
        var response = cartBO.update(publicId, request);

        return Response.ok(response).build();
    }

    @DELETE
    @Path("/{publicId}")
    public Response delete(@PathParam("publicId") UUID publicId) {
        cartBO.delete(publicId);

        return Response.noContent().build();
    }

    @POST
    @Path("/add-product")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addItemToCart(
            @Valid RequestAddProductCartJson request
            ) {
        var response = cartBO.addProduct(request);

        return Response.ok(response).build();
    }

    @PATCH
    @Path("/{publicId}/products/{productPublicId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateProductQuantity(
            @PathParam("publicId") UUID publicId,
            @PathParam("productPublicId") UUID productPublicId,
            @Valid RequestUpdateCartProductJson request
    ) {
        var response = cartBO.updateProductQuantity(publicId, productPublicId, request);

        return Response.ok(response).build();
    }

    @DELETE
    @Path("/{publicId}/products/{productPublicId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response removeProduct(
            @PathParam("publicId") UUID publicId,
            @PathParam("productPublicId") UUID productPublicId
    ) {
        var response = cartBO.removeProduct(publicId, productPublicId);

        return Response.ok(response).build();
    }

}