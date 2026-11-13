package controller;

import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.RentalBO;
import model.dao.RentalDAO;
import model.dto.request.rental.RequestAddItemJson;
import model.dto.response.rental.RequestCreateRentalJson;
import model.dto.response.rental.RequestUpdateRentalJson;
import model.dto.response.rental.ResponseRentalJson;

import java.util.List;
import java.util.UUID;

@Path("/cart")
@RequestScoped
public class CartController {

    @Inject
    RentalBO rentalBO;

    @Inject
    RentalDAO rentalDAO;


    @GET
    @Path("/details/{publicId}")
    //@RolesAllowed({"admin", "user"})
    @Authenticated
    @Produces(MediaType.APPLICATION_JSON)
    public Response getCartDetails(
            @PathParam("publicId") UUID publicId
    ) {

        var rental = rentalBO.getByPublicId(publicId);

        return Response.ok(rental).build();
    }

    @POST
    @Path("/create-with-item")
    @RolesAllowed({"admin", "user"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addItemToCart(
            RequestCreateRentalJson request
    ) {
        var response = rentalBO.createProjectWithItem(request);

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @GET
    @Path("/projects")
    //@RolesAllowed({"admin", "user"})
    @Authenticated
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMyCarts() {
        List<ResponseRentalJson> carts = rentalBO.listCartsByUser();

        return Response.ok(carts).build();
    }

    @PUT
    @Path("/{publicId}")
    @RolesAllowed({"admin", "user"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(
            @PathParam("publicId") UUID publicId,
            RequestUpdateRentalJson request
    ) {
        ResponseRentalJson response = rentalBO.update(publicId, request);

        return Response.ok(response).build();
    }

    @POST
    @RolesAllowed({"admin", "user"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response add(RequestCreateRentalJson request) {
        var response = rentalBO.createEmptyProject(request);

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @POST
    @Path("/{cartPublicId}/items")
    @RolesAllowed({"admin", "user"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addItem(
            @PathParam("cartPublicId") UUID cartPublicId,
            RequestAddItemJson request
    ) {
        rentalBO.addItem(cartPublicId, request);

        return Response.status(Response.Status.NO_CONTENT)
                .build();
    }

    @DELETE
    @Path("/{publicId}")
    @RolesAllowed({"admin", "user"})
    @Produces(MediaType.APPLICATION_JSON)
    public Response delete(
            @PathParam("publicId") UUID publicId
    ) {

        rentalBO.delete(publicId);

        return Response.noContent().build();
    }
}