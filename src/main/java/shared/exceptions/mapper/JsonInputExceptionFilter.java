package shared.exceptions.mapper;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import shared.ResponseErrorJson;

import java.util.List;

/**
 * Corpo JSON com tipo incompatível (texto no lugar de número, UUID inválido, enum desconhecido).
 * Substitui o mapper do Quarkus, que devolve o valor enviado e detalhes do parser.
 */
@Provider
public class JsonInputExceptionFilter implements ExceptionMapper<MismatchedInputException> {

    private static final String MESSAGE = "Um ou mais campos têm formato inválido.";

    @Override
    public Response toResponse(MismatchedInputException exception) {
        var field = field(exception.getPath());
        var fields = field == null
                ? List.<ResponseErrorJson.FieldError>of()
                : List.of(new ResponseErrorJson.FieldError(field, "Valor em formato inválido."));

        return ErrorResponses.json(Response.Status.BAD_REQUEST.getStatusCode(),
                new ResponseErrorJson(List.of(MESSAGE), fields));
    }

    private static String field(List<JsonMappingException.Reference> path) {
        var field = new StringBuilder();

        for (var reference : path) {
            if (reference.getFieldName() != null) {
                if (!field.isEmpty()) field.append('.');
                field.append(reference.getFieldName());
            } else if (reference.getIndex() >= 0) {
                field.append('[').append(reference.getIndex()).append(']');
            }
        }

        return field.isEmpty() ? null : field.toString();
    }
}
