package controller.admin;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.admin.AdminCouponBO;
import model.dto.request.coupon.RequestCouponJson;
import model.dto.request.coupon.RequestUpdateCouponStatusJson;

import java.util.UUID;

@Path("/admin/coupons")
@RequestScoped
@RolesAllowed("admin")
public class AdminCouponController {

    @Inject
    AdminCouponBO adminCouponBO;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(adminCouponBO.findAll()).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(@NotNull @Valid RequestCouponJson request) {
        var response = adminCouponBO.create(request);

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @PUT
    @Path("/{publicId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(
            @PathParam("publicId") UUID publicId,
            @NotNull @Valid RequestCouponJson request
    ) {
        return Response.ok(adminCouponBO.update(publicId, request)).build();
    }

    @PATCH
    @Path("/{publicId}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateStatus(
            @PathParam("publicId") UUID publicId,
            @NotNull @Valid RequestUpdateCouponStatusJson request
    ) {
        return Response.ok(adminCouponBO.updateStatus(publicId, request.active())).build();
    }

    @DELETE
    @Path("/{publicId}")
    public Response delete(@PathParam("publicId") UUID publicId) {
        adminCouponBO.delete(publicId);

        return Response.noContent().build();
    }
}
