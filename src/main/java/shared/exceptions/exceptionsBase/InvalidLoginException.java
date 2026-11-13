package shared.exceptions.exceptionsBase;

import jakarta.ws.rs.core.Response;

import java.util.List;

public class InvalidLoginException extends ExceptionBaseProject{

    public InvalidLoginException(){
        super("Email e/ou senha invalidos.");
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
