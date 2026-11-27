package controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import model.bo.AuthBO;
import model.dto.request.auth.RequestLoginJson;

@Path("/auth")
public class AuthController {

    @Inject
    AuthBO  authBO;

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(RequestLoginJson requestLoginJson) {
        var result = authBO.login(requestLoginJson);

        NewCookie cookie = new NewCookie.Builder("access_token")
                .value(result.tokens().getAccessToken())
                .httpOnly(true)
                .secure(false)
                .sameSite(NewCookie.SameSite.STRICT)
                .path("/")
                .maxAge(3600)
                .build();

        return Response.ok(result).cookie(cookie).build();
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
