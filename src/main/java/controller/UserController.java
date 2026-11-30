package controller;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.UserBO;
import model.dto.user.request.RequestChangePasswordJson;
import model.dto.user.request.RequestRegisterUserJson;
import model.dto.user.request.RequestUpdateProfileJson;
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

    // Conta do usuário autenticado: nenhum endpoint recebe identificador de usuário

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

    // Protegido em UserBO.addAdmin: exige a role "admin", exceto para criar o primeiro
    // administrador do sistema (bootstrap), quando ainda não existe nenhum admin.
    @POST
    @Path("/admin/create")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createAdmin(
            @Valid RequestRegisterUserJson request
    ){
        var response = userBO.addAdmin(request);

        return Response.status(200).entity(response).build();
    }
}
