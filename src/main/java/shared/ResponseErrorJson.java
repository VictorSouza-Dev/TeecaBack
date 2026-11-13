package shared;

import java.util.List;

public record ResponseErrorJson(List<String> errors) {

    public ResponseErrorJson(String error) {
        this(List.of(error));
    }
}
