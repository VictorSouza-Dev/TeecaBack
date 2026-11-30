package shared.exceptions.exceptionsBase;

import jakarta.ws.rs.core.Response;

import java.util.List;

public class ForbiddenException extends ExceptionBaseProject {

    public ForbiddenException(String message) {
        super(message);
    }

    @Override
    public int getStatusCode() {
        return Response.Status.FORBIDDEN.getStatusCode();
    }

    @Override
    public List<String> getErrors() {
        return List.of(getMessage());
    }
}
