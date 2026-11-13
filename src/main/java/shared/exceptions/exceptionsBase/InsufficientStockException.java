package shared.exceptions.exceptionsBase;

import java.util.List;

public class InsufficientStockException extends ExceptionBaseProject {

    public InsufficientStockException() {
        super("Estoque insuficiente.");
    }

    @Override
    public int getStatusCode() {
        return 0;
    }

    @Override
    public List<String> getErrors() {
        return List.of(getMessage());
    }
}
