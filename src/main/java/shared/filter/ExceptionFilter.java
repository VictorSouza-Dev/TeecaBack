package shared.filter;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import shared.ResponseErrorJson;

@Provider
public class ExceptionFilter implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {

        // Erros HTTP do próprio JAX-RS (ex.: id inválido na URL -> 404, método não permitido -> 405)
        // mantêm o status original em vez de virarem 500.
        if (exception instanceof WebApplicationException webException
                && webException.getResponse().getStatus() < 500) {
            return throwHttpError(webException.getResponse().getStatus());
        }

        return throwUnknowError();
    }

    private static Response throwHttpError(int status)
    {
        var message = status == Response.Status.NOT_FOUND.getStatusCode()
                ? "Recurso não encontrado."
                : "Requisição inválida.";

        return Response
                .status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ResponseErrorJson(message))
                .build();
    }

    private static Response throwUnknowError()
    {
        var errorResponse = new ResponseErrorJson("Erro desconhecido");

        return Response
                .status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(errorResponse)
                .build();
    }
}
