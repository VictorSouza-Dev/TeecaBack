package model.security.token.generator;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import model.entity.UserEntity;

@ApplicationScoped
public class JwtTokenGenerator {
    public String generateJwtToken(UserEntity user) {
        String roleParam = user.getRole().toString().toLowerCase();

        return Jwt
                .issuer("meu-sistema")
                .upn(user.getEmail() != null ? user.getEmail() : "victor@email.com")
                .groups(roleParam)
                .claim("uuid", user.getUserIdentifier().toString())
                .expiresIn(3600)
                .sign();
    }
}
