package controller.admin;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.admin.AdminAuditLogBO;
import model.dto.request.audit.RequestAuditLogFilterJson;

@Path("/admin/audit-logs")
@RequestScoped
@RolesAllowed("admin")
public class AdminAuditLogController {

    @Inject
    AdminAuditLogBO adminAuditLogBO;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll(@BeanParam @Valid RequestAuditLogFilterJson filter) {
        return Response.ok(adminAuditLogBO.findPage(filter)).build();
    }

    @GET
    @Path("/summary")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSummary(@BeanParam @Valid RequestAuditLogFilterJson filter) {
        return Response.ok(adminAuditLogBO.summary(filter)).build();
    }

    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    public Response clear() {
        return Response.ok(adminAuditLogBO.clear()).build();
    }
}
