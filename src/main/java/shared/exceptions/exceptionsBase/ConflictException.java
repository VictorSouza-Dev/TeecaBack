package shared.exceptions.exceptionsBase;

import jakarta.ws.rs.core.Response;

import java.util.List;

/** A operação é válida, mas conflita com o estado atual dos dados (ex.: registro em uso). */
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
