package model.services;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

/**
 * Faz o papel do envio de e-mail. O projeto não tem servidor de e-mail: em desenvolvimento o link
 * aparece no console do backend. O link dá acesso à conta, por isso só é registrado quando a
 * configuração permite (perfil dev).
 */
@ApplicationScoped
public class PasswordResetNotifier {

    private static final Logger LOG = Logger.getLogger(PasswordResetNotifier.class);

    @ConfigProperty(name = "teca.password-reset.log-link", defaultValue = "false")
    boolean logLink;

    public void send(String email, String link) {
        if (logLink) {
            LOG.infof("%n[E-MAIL SIMULADO] Redefinição de senha para %s:%n%s%n", email, link);
        } else {
            LOG.warn("Redefinição de senha solicitada, mas o envio de e-mail não está configurado.");
        }
    }
}
