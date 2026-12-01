package shared.exceptions.mapper;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import shared.ResponseErrorJson;

import java.util.Comparator;
import java.util.Objects;

/**
 * Bean Validation (@Valid nos endpoints): substitui o formato padrão do Quarkus
 * ({@code title}/{@code violations}) pelo {@link ResponseErrorJson} do projeto.
 * Os valores enviados não são devolvidos, só o nome do campo e a mensagem.
 */
@Provider
public class ValidationExceptionFilter implements ExceptionMapper<ConstraintViolationException> {

    private static final String MISSING_BODY = "O corpo da requisição é obrigatório.";

    @Context
    UriInfo uriInfo;

    @Context
    Request request;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        var violations = exception.getConstraintViolations();

        // Violação no retorno de um método é defeito do servidor, não do cliente.
        if (violations == null || violations.isEmpty()
                || violations.stream().anyMatch(ValidationExceptionFilter::isReturnValue)) {
            return ErrorResponses.unexpected(exception, request, uriInfo);
        }

        var fields = violations.stream()
                .map(violation -> new ResponseErrorJson.FieldError(field(violation), message(violation)))
                .distinct()
                .sorted(Comparator.comparing((ResponseErrorJson.FieldError f) -> Objects.toString(f.field(), ""))
                        .thenComparing(ResponseErrorJson.FieldError::message))
                .toList();

        var messages = fields.stream().map(ResponseErrorJson.FieldError::message).distinct().toList();

        return ErrorResponses.json(Response.Status.BAD_REQUEST.getStatusCode(),
                new ResponseErrorJson(messages, fields.stream().filter(f -> f.field() != null).toList()));
    }

    private static boolean isReturnValue(ConstraintViolation<?> violation) {
        for (Path.Node node : violation.getPropertyPath()) {
            if (node.getKind() == ElementKind.RETURN_VALUE) return true;
        }
        return false;
    }

    /**
     * Caminho do campo dentro do DTO, sem o método e o parâmetro do endpoint:
     * {@code login.requestLoginJson.email} vira {@code email};
     * {@code addCart.request.products[0].<list element>} vira {@code products[0]}.
     */
    private static String field(ConstraintViolation<?> violation) {
        var field = new StringBuilder();

        for (Path.Node node : violation.getPropertyPath()) {
            switch (node.getKind()) {
                case PROPERTY, CONTAINER_ELEMENT, BEAN -> {
                    if (node.isInIterable() && node.getIndex() != null && !field.isEmpty())
                        field.append('[').append(node.getIndex()).append(']');

                    if (node.getKind() == ElementKind.PROPERTY && node.getName() != null) {
                        if (!field.isEmpty()) field.append('.');
                        field.append(node.getName());
                    }
                }
                default -> {
                }
            }
        }

        return field.isEmpty() ? null : field.toString();
    }

    private static String message(ConstraintViolation<?> violation) {
        var annotation = violation.getConstraintDescriptor().getAnnotation();

        if (annotation instanceof NotNull && field(violation) == null) return MISSING_BODY;

        return violation.getMessage();
    }
}
