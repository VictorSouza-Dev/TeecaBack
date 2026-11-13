package shared.filter;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import shared.ResponseErrorJson;

@Provider
public class ExceptionFilter implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {

        return throwUnknowError();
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