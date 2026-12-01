package shared;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Formato único de erro da API (R19): {@code errors} traz as mensagens para exibir; {@code fields}
 * só aparece em erros de validação, ligando cada mensagem ao campo da requisição.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ResponseErrorJson(List<String> errors, List<FieldError> fields) {

    public ResponseErrorJson(List<String> errors) {
        this(errors, List.of());
    }

    public ResponseErrorJson(String error) {
        this(List.of(error));
    }

    public record FieldError(String field, String message) {
    }
}
