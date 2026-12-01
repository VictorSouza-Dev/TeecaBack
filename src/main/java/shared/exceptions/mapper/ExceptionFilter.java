package shared.exceptions.mapper;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Captura global (R19): toda exceção sem mapper mais específico termina aqui.
 * Erros HTTP 4xx do próprio JAX-RS viram uma mensagem por status; o resto é tratado
 * como erro inesperado (500 genérico, detalhes só no log).
 */
@Provider
public class ExceptionFilter implements ExceptionMapper<Throwable> {

    @Context
    UriInfo uriInfo;

    @Context
    Request request;

    @Override
    public Response toResponse(Throwable exception) {

        if (exception instanceof WebApplicationException webException
                && webException.getResponse().getStatus() < 500) {
            var status = webException.getResponse().getStatus();
            return ErrorResponses.json(status, messageFor(status));
        }

        return ErrorResponses.unexpected(exception, request, uriInfo);
    }

    private static String messageFor(int status) {
        return switch (status) {
            case 401 -> "Autenticação necessária.";
            case 403 -> "Acesso negado.";
            case 404 -> "Recurso não encontrado.";
            case 405 -> "Método não permitido para este recurso.";
            case 406 -> "Formato de resposta não suportado.";
            case 413 -> "A requisição excede o tamanho máximo permitido.";
            case 415 -> "Formato de conteúdo não suportado.";
            default -> "Requisição inválida.";
        };
    }
}
