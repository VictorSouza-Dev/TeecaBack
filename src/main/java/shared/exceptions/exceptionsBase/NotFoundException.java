package shared.exceptions.exceptionsBase;

import jakarta.ws.rs.core.Response;

import java.util.List;

public class NotFoundException extends ExceptionBaseProject {

    public NotFoundException(String message){
        super(message);
    }

    @Override
    public int getStatusCode() {
        return Response.Status.NOT_FOUND.getStatusCode();
    }

    @Override
    public List<String> getErrors() {
        return List.of(getMessage());
    }
}
