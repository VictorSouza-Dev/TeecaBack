package shared.exceptions.mapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.logging.Logger;
import shared.ResponseErrorJson;

final class ErrorResponses {

    static final String UNEXPECTED_MESSAGE = "Erro desconhecido";

    private static final Logger LOG = Logger.getLogger(ErrorResponses.class);

    private ErrorResponses() {
    }

    static Response json(int status, ResponseErrorJson body) {
        return Response
                .status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(body)
                .build();
    }

    static Response json(int status, String message) {
        return json(status, new ResponseErrorJson(message));
    }

    static Response unexpected(Throwable exception, Request request, UriInfo uriInfo) {
        logUnexpected(exception, request, uriInfo);

        return json(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), UNEXPECTED_MESSAGE);
    }

    static void logUnexpected(Throwable exception, Request request, UriInfo uriInfo) {
        try {
            LOG.errorf(exception, "Erro inesperado ao processar %s %s",
                    request.getMethod(), uriInfo.getRequestUri().getRawPath());
        } catch (RuntimeException contextUnavailable) {
            LOG.error("Erro inesperado ao processar a requisição", exception);
        }
    }
}
