package model.security.token;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import model.entity.UserEntity;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class JwtTokenGenerator {

    @ConfigProperty(name = "teca.auth.session-duration-seconds")
    int sessionDurationSeconds;

    public String generateJwtToken(UserEntity user) {
        String roleParam = user.getRole().toString().toLowerCase();

        return Jwt
                .issuer("meu-sistema")
                .upn(user.getEmail() != null ? user.getEmail() : "victor@email.com")
                .groups(roleParam)
                .claim("uuid", user.getPublicId().toString())
                .expiresIn(sessionDurationSeconds)
                .sign();
    }
}
