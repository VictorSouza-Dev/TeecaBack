package model.services;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.UserDAO;
import model.entity.UserEntity;
import model.entity.enums.UserRole;
import model.security.cryptography.BCryptEncrypter;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.Optional;

@ApplicationScoped
public class AdminBootstrap {

    private static final Logger LOG = Logger.getLogger(AdminBootstrap.class);

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 72;

    @ConfigProperty(name = "teca.admin.name", defaultValue = "Administrador")
    String name;

    @ConfigProperty(name = "teca.admin.email")
    Optional<String> email;

    @ConfigProperty(name = "teca.admin.password")
    Optional<String> password;

    @Inject UserDAO userDAO;
    @Inject BCryptEncrypter encrypter;

    @Transactional
    void onStart(@Observes StartupEvent event) {
        if (userDAO.existsByRole(UserRole.ADMIN)) return;

        var adminEmail = email.map(String::trim).filter(value -> !value.isEmpty());
        var adminPassword = password.filter(value -> !value.isBlank());

        if (adminEmail.isEmpty() || adminPassword.isEmpty()) {
            LOG.warn("Nenhum administrador cadastrado. Defina TECA_ADMIN_EMAIL e TECA_ADMIN_PASSWORD "
                    + "(ou teca.admin.email / teca.admin.password) e reinicie para criar o primeiro.");
            return;
        }

        var pwd = adminPassword.get();
        if (pwd.length() < MIN_PASSWORD_LENGTH || pwd.length() > MAX_PASSWORD_LENGTH) {
            LOG.errorf("Administrador inicial não criado: a senha deve ter de %d a %d caracteres.",
                    MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH);
            return;
        }

        var existing = userDAO.getByEmail(adminEmail.get());
        if (existing != null) {
            LOG.errorf("Administrador inicial não criado: o e-mail %s já pertence a um usuário comum. "
                    + "Use outro e-mail em teca.admin.email.", adminEmail.get());
            return;
        }

        var admin = new UserEntity();
        admin.setName(name.trim());
        admin.setEmail(adminEmail.get());
        admin.setPassword(encrypter.hashPassword(pwd));
        admin.setRole(UserRole.ADMIN);

        userDAO.save(admin);

        LOG.infof("Administrador inicial criado: %s", adminEmail.get());
    }
}
