package shared.exceptions.mapper;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import shared.ResponseErrorJson;
import shared.exceptions.ExceptionBaseProject;

/** Exceções de negócio: cada uma define o status e as mensagens que o cliente pode ver. */
@Provider
public class ProjectExceptionFilter implements ExceptionMapper<ExceptionBaseProject> {

    @Context
    UriInfo uriInfo;

    @Context
    Request request;

    @Override
    public Response toResponse(ExceptionBaseProject exceptionBaseProject) {
        var status = exceptionBaseProject.getStatusCode();

        // Falhas internas previstas (ex.: gravar imagem) mantêm a mensagem própria, mas ficam no log.
        if (status >= Response.Status.INTERNAL_SERVER_ERROR.getStatusCode())
            ErrorResponses.logUnexpected(exceptionBaseProject, request, uriInfo);

        return ErrorResponses.json(status, new ResponseErrorJson(exceptionBaseProject.getErrors()));
    }
}
