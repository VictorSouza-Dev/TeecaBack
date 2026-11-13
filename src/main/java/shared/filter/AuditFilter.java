package shared.filter;

import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import model.entity.AuditLog;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.time.LocalDateTime;
import java.util.Optional;

@Provider
public class AuditFilter implements ContainerRequestFilter {

    @Inject
    JsonWebToken jwt;

//    @Inject
//    AuditBO auditBO;

    @Override
    public void filter(ContainerRequestContext requestContext) {

        String method = Optional.ofNullable(requestContext.getMethod())
                .orElse("UNKNOWN")
                .toUpperCase();

        String path = Optional.ofNullable(requestContext.getUriInfo())
                .map(uri -> uri.getPath())
                .orElse("UNKNOWN");

        if ("GET".equals(method)) {
            return;
        }

        AuditLog log = new AuditLog();
        log.timestamp = LocalDateTime.now();
        log.httpMethod = method;
        log.action = traduzirAcao(method, path);
        log.userEmail = extractUserEmail();
        log.ipAddress = extractIp(requestContext);

        log.details = "Rota acessada: " + path;

        try {
            //auditBO.save(log);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String extractUserEmail() {
        try {
            return (jwt != null && jwt.getName() != null)
                    ? jwt.getName()
                    : "ANONYMOUS";
        } catch (Exception e) {
            return "ANONYMOUS";
        }
    }

    private String extractIp(ContainerRequestContext ctx) {
        String forwarded = ctx.getHeaderString("X-Forwarded-For");

        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }

        return Optional.ofNullable(ctx.getHeaderString("X-Real-IP"))
                .orElse("UNKNOWN");
    }

    private String traduzirAcao(String method, String path) {
        if (path == null || "UNKNOWN".equals(path)) {
            return method + "_UNKNOWN_PATH";
        }

        String pathFormatado = path.replaceAll("[^a-zA-Z0-9/]", "_")
                .replace("/", "_")
                .toUpperCase();

        if (pathFormatado.startsWith("__")) {
            pathFormatado = pathFormatado.replaceAll("^_+", "_");
        }

        return method + pathFormatado;
    }
}