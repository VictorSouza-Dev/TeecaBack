package shared.filter;

import io.quarkus.vertx.http.runtime.CurrentVertxRequest;
import io.quarkus.vertx.http.runtime.filters.Filters;
import io.quarkus.vertx.http.runtime.security.QuarkusHttpUser;
import io.vertx.core.http.HttpMethod;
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

/**
 * Auditoria automática de todas as requisições HTTP. Trabalha em duas camadas:
 * <ol>
 *   <li>Um filtro do Vert.x, que roda antes da autenticação e só publica o registro quando a
 *       resposta termina. Assim o status é o realmente enviado, inclusive em respostas que nunca
 *       chegam ao JAX-RS (token inválido, rota inexistente).</li>
 *   <li>Um {@link ContainerResponseFilter}, que anota qual controller e método atenderam.</li>
 * </ol>
 * A gravação é feita de forma assíncrona por {@link model.bo.AuditLogBO}.
 */
@Provider
public class AuditFilter implements ContainerResponseFilter {

    private static final Logger LOG = Logger.getLogger(AuditFilter.class);

    private static final String HANDLER_KEY = "teca.audit.handler";

    /** A consulta da própria auditoria não gera novos registros. */
    private static final String AUDIT_PATH = "/admin/audit-logs";
    /** Endpoints internos do Quarkus (OpenAPI, Dev UI), que não são da aplicação. */
    private static final String NON_APPLICATION_PREFIX = "/q/";

    /** Maior que o dos filtros de CORS e de autenticação do Quarkus, para rodar antes deles. */
    private static final int PRIORITY = 1000;

    /** Convenção (nginx) para o cliente que desconectou antes de receber qualquer resposta. */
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
        // O preflight de CORS é disparado pelo navegador, não é uma ação do usuário
        var preflight = HttpMethod.OPTIONS.equals(request.method())
                && request.getHeader("Access-Control-Request-Method") != null;

        return !preflight
                && !path.equals(AUDIT_PATH)
                && !path.startsWith(AUDIT_PATH + "/")
                && !path.startsWith(NON_APPLICATION_PREFIX);
    }

    /** Nunca propaga erros: a auditoria não pode derrubar a requisição, mas toda falha é registrada em log. */
    private void publish(RoutingContext context, String endpoint, Instant accessedAt, boolean completed) {
        var httpMethod = context.request().method().name();

        try {
            var response = context.response();
            var status = !completed && !response.headWritten() ? CLIENT_CLOSED_REQUEST : response.getStatusCode();
            Handler handler = context.get(HANDLER_KEY);

            var access = new AccessEvent(
                    authenticatedUserId(context),
                    httpMethod,
                    handler == null ? null : handler.controller(),
                    handler == null ? null : handler.methodName(),
                    endpoint,
                    status,
                    accessedAt
            );

            // A stack trace de uma falha assíncrona já é registrada pelo Quarkus; aqui fica o contexto
            accesses.fireAsync(access).whenComplete((ignored, failure) -> {
                if (failure != null)
                    LOG.errorf("Auditoria não gravada: %s %s (status %d)", httpMethod, endpoint, status);
            });
        } catch (RuntimeException ex) {
            LOG.errorf(ex, "Auditoria não publicada: %s %s", httpMethod, endpoint);
        }
    }

    /**
     * Identificador público do usuário autenticado, lido da identidade que o Quarkus já validou
     * (assinatura e validade do token, e conta ativa em {@code ActiveUserAugmentor}).
     * Nulo para acessos anônimos ou com token recusado.
     */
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
