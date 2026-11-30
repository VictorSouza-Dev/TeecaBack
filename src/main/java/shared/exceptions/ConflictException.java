package shared.exceptions;

import jakarta.ws.rs.core.Response;

import java.util.List;

public class ConflictException extends ExceptionBaseProject {

    public ConflictException(String message) {
        super(message);
    }

    @Override
    public int getStatusCode() {
        return Response.Status.CONFLICT.getStatusCode();
    }

    @Override
    public List<String> getErrors() {
        return List.of(getMessage());
    }
}
