package controller;

import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.CartBO;
import model.dto.request.cart.RequestAddProductCartJson;
import model.dto.request.rental.RequestAddProductJson;
import model.dto.request.cart.RequestCreateCartJson;
import model.dto.response.rental.RequestUpdateRentalJson;
import model.dto.response.rental.ResponseRentalJson;

import java.util.UUID;

@Path("/cart")
@RequestScoped
public class CartController {

    @Inject
    CartBO cartBO;

    @GET
    @Path("/me")
    @Authenticated
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMyCarts() {
        var response = cartBO.getMyCarts();

        return Response.ok(response).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addCart(
            @Valid RequestCreateCartJson request
    ) {
        cartBO.create(request);

        //return Response.status(Response.Status.CREATED).entity(response).build();

        return Response.noContent().build();
    }

    @POST
    @Path("/add-product")
    @Authenticated
    public Response addItemToCart(
            @Valid RequestAddProductCartJson request
            ) {
        cartBO.addProduct(request);

        return Response.noContent().build();
    }


//    @GET
//    @Path("/details/{publicId}")
//    //@RolesAllowed({"admin", "user"})
//    @Authenticated
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response getCartDetails(
//            @PathParam("publicId") UUID publicId
//    ) {
//
//        var rental = rentalBO.getByPublicId(publicId);
//
//        return Response.ok(rental).build();
//    }
//
//    @PUT
//    @Path("/{publicId}")
//    @RolesAllowed({"admin", "user"})
//    @Consumes(MediaType.APPLICATION_JSON)
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response update(
//            @PathParam("publicId") UUID publicId,
//            RequestUpdateRentalJson request
//    ) {
//        ResponseRentalJson response = rentalBO.update(publicId, request);
//
//        return Response.ok(response).build();
//    }
//
//    @POST
//    @RolesAllowed({"admin", "user"})
//    @Consumes(MediaType.APPLICATION_JSON)
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response add(RequestCreateCartJson request) {
//        var response = rentalBO.createEmptyProject(request);
//
//        return Response.status(Response.Status.CREATED).entity(response).build();
//    }
//
//    @POST
//    @Path("/{cartPublicId}/items")
//    @RolesAllowed({"admin", "user"})
//    @Consumes(MediaType.APPLICATION_JSON)
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response addItem(
//            @PathParam("cartPublicId") UUID cartPublicId,
//            RequestAddProductJson request
//    ) {
//        rentalBO.addItem(cartPublicId, request);
//
//        return Response.status(Response.Status.NO_CONTENT)
//                .build();
//    }
//
//    @DELETE
//    @Path("/{publicId}")
//    @RolesAllowed({"admin", "user"})
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response delete(
//            @PathParam("publicId") UUID publicId
//    ) {
//
//        rentalBO.delete(publicId);
//
//        return Response.noContent().build();
//    }
}