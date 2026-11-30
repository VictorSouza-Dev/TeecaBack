package model.dto.user.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class ResponseUserProfileJson {
    private String name;
    private String email;
    private String role;
    private String phone;
    private String photoUrl;
    private Instant createdAt;
}
