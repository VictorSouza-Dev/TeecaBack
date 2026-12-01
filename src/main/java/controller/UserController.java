package controller;

import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.UserBO;
import model.dto.request.user.RequestChangePasswordJson;
import model.dto.request.user.RequestRegisterUserJson;
import model.dto.request.user.RequestUpdateProfileJson;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

@Path("/user")
public class UserController {

    @Inject
    UserBO userBO;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addUser(@Valid RequestRegisterUserJson user) {
        var result = userBO.add(user);

        return Response.status(201).entity(result).build();
    }

    @GET
    @Path("/me")
    @Produces(MediaType.APPLICATION_JSON)
    @Authenticated
    public Response getUser() {
        var result = userBO.getUserProfile();

        return Response.status(200).entity(result).build();
    }

    @PUT
    @Path("/me")
    @Authenticated
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateProfile(@NotNull @Valid RequestUpdateProfileJson request) {
        return Response.ok(userBO.updateProfile(request)).build();
    }

    @PUT
    @Path("/me/password")
    @Authenticated
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response changePassword(@NotNull @Valid RequestChangePasswordJson request) {
        userBO.changePassword(request);

        return Response.noContent().build();
    }

    @GET
    @Path("/me/photo")
    @Authenticated
    @Produces("image/jpeg")
    public Response getPhoto() {
        return Response.ok(userBO.getPhoto())
                .type("image/jpeg")
                .header("Cache-Control", "private, max-age=86400")
                .build();
    }

    @PUT
    @Path("/me/photo")
    @Authenticated
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updatePhoto(@RestForm("image") FileUpload image) {
        return Response.ok(userBO.updatePhoto(image)).build();
    }

    @DELETE
    @Path("/me/photo")
    @Authenticated
    @Produces(MediaType.APPLICATION_JSON)
    public Response removePhoto() {
        return Response.ok(userBO.removePhoto()).build();
    }

    /**
     * Só um administrador logado cria outro. O primeiro administrador é criado na inicialização
     * por {@link model.services.AdminBootstrap}, a partir de teca.admin.email / teca.admin.password.
     */
    @POST
    @Path("/admin/create")
    @RolesAllowed("admin")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createAdmin(
            @NotNull @Valid RequestRegisterUserJson request
    ){
        var response = userBO.addAdmin(request);

        return Response.status(Response.Status.CREATED).entity(response).build();
    }
}
