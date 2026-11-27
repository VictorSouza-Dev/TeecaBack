package shared.filter;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import shared.ResponseErrorJson;
import shared.exceptions.exceptionsBase.ExceptionBaseProject;

import java.util.logging.Logger;

@Provider
public class ProjectExceptionFilter implements ExceptionMapper<ExceptionBaseProject> {
    @Override
    public Response toResponse(ExceptionBaseProject exceptionBaseProject) {

        return Response
                .status(exceptionBaseProject.getStatusCode())
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ResponseErrorJson(exceptionBaseProject.getErrors()))
                .build();
    }
}
