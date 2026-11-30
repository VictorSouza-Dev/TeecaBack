package shared.filter;

import io.quarkus.vertx.http.runtime.CurrentVertxRequest;
import io.quarkus.vertx.http.runtime.filters.Filters;
import io.quarkus.vertx.http.runtime.security.QuarkusHttpUser;
import io.vertx.core.http.HttpMethod;
import io.vertx.core.http.HttpHeaders;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.event.Event;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.Provider;
import model.bo.AuditLogBO.AccessEvent;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.logging.Logger;

import java.time.Instant;
import java.util.UUID;

@Provider
public class AuditFilter implements ContainerResponseFilter {

    private static final Logger LOG = Logger.getLogger(AuditFilter.class);

    private static final String HANDLER_KEY = "teca.audit.handler";

    private static final String AUDIT_PATH = "/admin/audit-logs";
    private static final String NON_APPLICATION_PREFIX = "/q/";

    private static final int PRIORITY = 1000;

    private static final int CLIENT_CLOSED_REQUEST = 499;

    private record Handler(String controller, String methodName) {
    }

    @Context
    ResourceInfo resourceInfo;

    @Inject
    CurrentVertxRequest currentRequest;

    @Inject
    Event<AccessEvent> accesses;

    void register(@Observes Filters filters) {
        filters.register(this::track, PRIORITY);
    }

    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        var resourceClass = resourceInfo.getResourceClass();
        var resourceMethod = resourceInfo.getResourceMethod();
        var routing = currentRequest.getCurrent();

        if (resourceClass != null && resourceMethod != null && routing != null) {
            routing.put(HANDLER_KEY, new Handler(resourceClass.getSimpleName(), resourceMethod.getName()));
        }
    }

    private void track(RoutingContext context) {
        if (isAudited(context.request(), context.normalizedPath())) {
            var accessedAt = Instant.now();
            var endpoint = context.normalizedPath();

            context.addEndHandler(result -> publish(context, endpoint, accessedAt, result.succeeded()));
        }

        context.next();
    }

    private static boolean isAudited(HttpServerRequest request, String path) {
        var preflight = HttpMethod.OPTIONS.equals(request.method())
                && request.getHeader("Access-Control-Request-Method") != null;

        return !preflight
                && !path.equals(AUDIT_PATH)
                && !path.startsWith(AUDIT_PATH + "/")
                && !path.startsWith(NON_APPLICATION_PREFIX);
    }

    private void publish(RoutingContext context, String endpoint, Instant accessedAt, boolean completed) {
        var httpMethod = context.request().method().name();

        try {
            var response = context.response();
            var status = !completed && !response.headWritten() ? CLIENT_CLOSED_REQUEST : response.getStatusCode();
            Handler handler = context.get(HANDLER_KEY);

            var request = context.request();

            var access = new AccessEvent(
                    authenticatedUserId(context),
                    httpMethod,
                    handler == null ? null : handler.controller(),
                    handler == null ? null : handler.methodName(),
                    endpoint,
                    status,
                    accessedAt,
                    clientIp(request),
                    AuditSanitizer.queryString(request.query()),
                    AuditSanitizer.headers(request.headers()),
                    payload(context)
            );

            accesses.fireAsync(access).whenComplete((ignored, failure) -> {
                if (failure != null)
                    LOG.errorf("Auditoria não gravada: %s %s (status %d)", httpMethod, endpoint, status);
            });
        } catch (RuntimeException ex) {
            LOG.errorf(ex, "Auditoria não publicada: %s %s", httpMethod, endpoint);
        }
    }

    /**
     * IP de quem abriu a conexão. Headers como X-Forwarded-For só são considerados quando o Quarkus
     * está configurado para isso (quarkus.http.proxy.*), e então o Vert.x já os aplica aqui;
     * o valor enviado pelo cliente nunca é lido diretamente.
     */
    private static String clientIp(HttpServerRequest request) {
        var address = request.remoteAddress();

        return address == null ? null : address.hostAddress();
    }

    private static String payload(RoutingContext context) {
        AuditPayloadInterceptor.CapturedPayload captured = context.get(AuditPayloadInterceptor.PAYLOAD_KEY);

        if (captured != null) {
            return AuditSanitizer.payload(
                    captured.body(), captured.totalBytes(), captured.overflow(), captured.contentType());
        }

        var headers = context.request().headers();
        var contentType = headers.get(HttpHeaders.CONTENT_TYPE);
        var length = contentLength(headers.get(HttpHeaders.CONTENT_LENGTH));
        var chunked = headers.contains(HttpHeaders.TRANSFER_ENCODING);

        if (length <= 0 && !chunked) return null;

        if (!AuditSanitizer.isTextual(contentType)) return AuditSanitizer.omitted(contentType, length);

        return "[corpo não processado pela aplicação" + (length > 0 ? ", " + length + " bytes" : "") + "]";
    }

    private static long contentLength(String value) {
        if (value == null) return -1;

        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static UUID authenticatedUserId(RoutingContext context) {
        if (!(context.user() instanceof QuarkusHttpUser user)
                || !(user.getSecurityIdentity().getPrincipal() instanceof JsonWebToken jwt)) {
            return null;
        }

        String uuid = jwt.getClaim("uuid");

        if (uuid == null) return null;

        try {
            return UUID.fromString(uuid);
        } catch (IllegalArgumentException ex) {
            LOG.warn("Token autenticado com a claim 'uuid' em formato inválido.");
            return null;
        }
    }
}
