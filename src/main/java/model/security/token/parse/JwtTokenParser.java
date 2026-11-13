package model.security.token.parse;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import model.dao.UserDAO;
import model.entity.UserEntity;
import org.eclipse.microprofile.jwt.JsonWebToken;
import shared.exceptions.exceptionsBase.InvalidTokenException;

import java.util.UUID;

@RequestScoped
public class JwtTokenParser {

    @Inject
    JsonWebToken jwt;
    @Inject
    UserDAO userDAO;

    public UserEntity getUser() {
        String uuid = jwt.getClaim("uuid");

        if (uuid == null || uuid.isBlank()) {
            throw new InvalidTokenException();
        }

        UUID userIdentifier = UUID.fromString(uuid);

        return userDAO.getByUUID(userIdentifier);
    }
}
