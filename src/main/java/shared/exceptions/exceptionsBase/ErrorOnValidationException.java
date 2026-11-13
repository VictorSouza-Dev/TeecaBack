package shared.exceptions.exceptionsBase;

import jakarta.ws.rs.core.Response;

import java.util.List;

public class ErrorOnValidationException extends ExceptionBaseProject{

    private final List<String> errors;

    public ErrorOnValidationException(List<String> errors) {
        super("");
        this.errors = errors;
    }

    @Override
    public int getStatusCode() {
        return Response.Status.BAD_REQUEST.getStatusCode();
    }

    @Override
    public List<String> getErrors() {
        return this.errors;
    }
}
