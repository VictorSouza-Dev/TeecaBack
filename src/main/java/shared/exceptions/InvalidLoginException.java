package shared.exceptions;

import jakarta.ws.rs.core.Response;

import java.util.List;

public class InvalidLoginException extends ExceptionBaseProject{

    public InvalidLoginException(){
        super("Email e/ou senha inválidos.");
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
