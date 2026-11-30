package controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.admin.AdminAuditLogBO;
import model.dto.request.audit.RequestAuditLogFilterJson;

/** As requisições deste caminho não são auditadas (ver AuditFilter). */
@Path("/admin/audit-logs")
@RequestScoped
@RolesAllowed("admin")
public class AdminAuditLogController {

    @Inject
    AdminAuditLogBO adminAuditLogBO;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll(@BeanParam RequestAuditLogFilterJson filter) {
        return Response.ok(adminAuditLogBO.findPage(filter)).build();
    }

    @GET
    @Path("/summary")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSummary(@BeanParam RequestAuditLogFilterJson filter) {
        return Response.ok(adminAuditLogBO.summary(filter)).build();
    }
}
