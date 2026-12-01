package controller;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import model.bo.AuthBO;
import model.bo.PasswordResetBO;
import model.dto.request.auth.RequestForgotPasswordJson;
import model.dto.request.auth.RequestLoginJson;
import model.dto.request.auth.RequestResetPasswordJson;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@Path("/auth")
public class AuthController {

    @Inject
    AuthBO  authBO;

    @Inject
    PasswordResetBO passwordResetBO;

    @ConfigProperty(name = "teca.auth.session-duration-seconds")
    int sessionDurationSeconds;

    @POST
    @Path("/forgot-password")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response forgotPassword(@NotNull @Valid RequestForgotPasswordJson request) {
        passwordResetBO.requestReset(request);

        return Response.noContent().build();
    }

    @POST
    @Path("/reset-password")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response resetPassword(@NotNull @Valid RequestResetPasswordJson request) {
        passwordResetBO.resetPassword(request);

        return Response.noContent().build();
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(@NotNull @Valid RequestLoginJson requestLoginJson) {
        var result = authBO.login(requestLoginJson);

        NewCookie cookie = new NewCookie.Builder("access_token")
                .value(result.accessToken())
                .httpOnly(true)
                .secure(false)
                .sameSite(NewCookie.SameSite.STRICT)
                .path("/")
                .maxAge(sessionDurationSeconds)
                .build();

        return Response.ok(result.profile()).cookie(cookie).build();
    }

    @POST
    @Path("/logout")
    @Produces(MediaType.APPLICATION_JSON)
    public Response logout() {

        NewCookie cookie = new NewCookie.Builder("access_token")
                .value("")
                .path("/")
                .maxAge(0)
                .httpOnly(true)
                .secure(false)
                .build();

        return Response.ok()
                .cookie(cookie)
                .build();
    }
}
