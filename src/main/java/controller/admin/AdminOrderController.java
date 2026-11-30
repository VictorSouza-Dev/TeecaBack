package controller.admin;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.admin.AdminOrderBO;
import model.dto.request.order.RequestRefundOrderJson;

import java.util.UUID;

@Path("/admin/orders")
@RequestScoped
@RolesAllowed("admin")
public class AdminOrderController {

    @Inject
    AdminOrderBO adminOrderBO;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        return Response.ok(adminOrderBO.findAll()).build();
    }

    @GET
    @Path("/{publicId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("publicId") UUID publicId) {
        return Response.ok(adminOrderBO.findByPublicId(publicId)).build();
    }

    @POST
    @Path("/{publicId}/refund")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response refund(
            @PathParam("publicId") UUID publicId,
            @NotNull @Valid RequestRefundOrderJson request
    ) {
        return Response.ok(adminOrderBO.refund(publicId, request)).build();
    }
}
