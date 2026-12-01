package controller;

import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.OrderBO;
import model.bo.PaymentBO;
import model.dto.request.order.RequestCreateOrderJson;
import model.dto.request.payment.RequestPaymentJson;
import model.dto.request.payment.RequestSimulatePaymentJson;

import java.util.UUID;

@Path("/order")
@RequestScoped
@Authenticated
public class OrderController {

    @Inject
    OrderBO orderBO;

    @Inject
    PaymentBO paymentBO;

    @GET
    @Path("/checkout/{cartPublicId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response preview(
            @PathParam("cartPublicId") UUID cartPublicId,
            @QueryParam("coupon") String coupon
    ) {
        return Response.ok(orderBO.preview(cartPublicId, coupon)).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(@NotNull @Valid RequestCreateOrderJson request) {
        var response = orderBO.create(request);

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @GET
    @Path("/me")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMyOrders() {
        return Response.ok(orderBO.getMyOrders()).build();
    }

    @GET
    @Path("/{publicId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("publicId") UUID publicId) {
        return Response.ok(orderBO.getByPublicId(publicId)).build();
    }

    @POST
    @Path("/{publicId}/cancel")
    @Produces(MediaType.APPLICATION_JSON)
    public Response cancel(@PathParam("publicId") UUID publicId) {
        return Response.ok(orderBO.cancel(publicId)).build();
    }

    @POST
    @Path("/{publicId}/payments")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response pay(
            @PathParam("publicId") UUID publicId,
            @NotNull @Valid RequestPaymentJson request
    ) {
        var response = paymentBO.pay(publicId, request);

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @POST
    @Path("/{publicId}/payments/{paymentPublicId}/simulate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response simulate(
            @PathParam("publicId") UUID publicId,
            @PathParam("paymentPublicId") UUID paymentPublicId,
            @NotNull @Valid RequestSimulatePaymentJson request
    ) {
        return Response.ok(paymentBO.simulate(publicId, paymentPublicId, request)).build();
    }
}
