package model.services;

import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

@ApplicationScoped
public class PasswordResetNotifier {

    private static final Logger LOG = Logger.getLogger(PasswordResetNotifier.class);

    public void send(String email, String link) {
        LOG.warn("Redefinição de senha solicitada, mas o envio de e-mail não está configurado.");
    }
}
