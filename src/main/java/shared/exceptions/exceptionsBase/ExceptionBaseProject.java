package shared.exceptions.exceptionsBase;

import java.util.List;

public abstract class ExceptionBaseProject extends RuntimeException {

    protected ExceptionBaseProject(String message) {
        super(message);
    }

    public abstract int getStatusCode();

    public abstract List<String> getErrors();
}
