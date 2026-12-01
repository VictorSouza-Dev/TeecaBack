package controller.admin;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.admin.AdminDashboardBO;

@Path("/admin/dashboard")
@RequestScoped
@RolesAllowed("admin")
public class AdminDashboardController {

    @Inject
    AdminDashboardBO adminDashboardBO;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDashboard() {
        return Response.ok(adminDashboardBO.getDashboard()).build();
    }
}
