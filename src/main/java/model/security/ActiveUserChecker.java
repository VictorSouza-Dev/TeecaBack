package model.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import model.dao.UserDAO;

import java.util.UUID;

/** Consulta, a cada requisição autenticada, se a conta do token ainda está ativa. */
@ApplicationScoped
public class ActiveUserChecker {

    @Inject
    UserDAO userDAO;

    @ActivateRequestContext
    public boolean isActive(String uuid) {
        if (uuid == null || uuid.isBlank()) return false;

        try {
            var user = userDAO.getByUUID(UUID.fromString(uuid));
            return user != null && user.isActive();
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
