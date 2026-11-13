package shared.exceptions.exceptionsBase;

import jakarta.ws.rs.core.Response;

import java.util.List;

public class InvalidTokenException extends ExceptionBaseProject{

    public InvalidTokenException() {
        super("O token fornecido é inválido");
    }

    @Override
    public int getStatusCode() {
        return Response.Status.UNAUTHORIZED.getStatusCode();
    }

    @Override
    public List<String> getErrors() {
        return List.of(getMessage());
    }
}
