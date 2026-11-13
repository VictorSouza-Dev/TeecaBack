package model.dto.response.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import model.dto.response.auth.ResponsesTokensJson;

@Data
@AllArgsConstructor
public class ResponseRegisteredUserJson {
    private String email;
    private ResponsesTokensJson tokens;
}
