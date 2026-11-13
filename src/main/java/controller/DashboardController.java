package controller;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.DashboardBO;

@Path("/dashboard")
@RequestScoped
public class DashboardController {

    @Inject
    DashboardBO dashboardBO;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDashboard(){

        var response = dashboardBO.getDashboard();

        return Response.ok(response).build();
    }
}
