package shared.exceptions.mapper;

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

public class SecurityExceptionFilter {

    @ServerExceptionMapper
    public Response unauthorized(UnauthorizedException exception) {
        return notAuthenticated();
    }

    @ServerExceptionMapper
    public Response authenticationFailed(AuthenticationFailedException exception) {
        return notAuthenticated();
    }

    @ServerExceptionMapper
    public Response forbidden(ForbiddenException exception) {
        return ErrorResponses.json(Response.Status.FORBIDDEN.getStatusCode(),
                "Você não tem permissão para acessar este recurso.");
    }

    private static Response notAuthenticated() {
        return ErrorResponses.json(Response.Status.UNAUTHORIZED.getStatusCode(),
                "Autenticação necessária. Entre novamente para continuar.");
    }
}
