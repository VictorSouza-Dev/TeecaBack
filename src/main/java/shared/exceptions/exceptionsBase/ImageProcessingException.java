package shared.exceptions.exceptionsBase;

import jakarta.ws.rs.core.Response;

import java.util.List;

public class ImageProcessingException extends ExceptionBaseProject {

    public ImageProcessingException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }

    @Override
    public int getStatusCode() {
        return Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
    }

    @Override
    public List<String> getErrors() {
        return List.of("Não foi possível salvar a imagem. Tente novamente.");
    }
}
