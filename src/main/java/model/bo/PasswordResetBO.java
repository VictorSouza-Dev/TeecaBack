package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.PasswordResetTokenDAO;
import model.dao.UserDAO;
import model.dto.request.auth.RequestForgotPasswordJson;
import model.dto.request.auth.RequestResetPasswordJson;
import model.entity.PasswordResetTokenEntity;
import model.security.cryptography.BCryptEncrypter;
import model.security.token.PasswordResetTokens;
import model.services.PasswordResetNotifier;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Recuperação de senha por um link de uso único e com validade curta. */
@RequestScoped
public class PasswordResetBO {

    private static final String INVALID_LINK =
            "O link de redefinição é inválido ou expirou. Solicite um novo.";

    @Inject UserDAO userDAO;
    @Inject PasswordResetTokenDAO tokenDAO;
    @Inject PasswordResetTokens tokens;
    @Inject PasswordResetNotifier notifier;
    @Inject BCryptEncrypter encrypter;

    @ConfigProperty(name = "teca.frontend-url", defaultValue = "http://localhost:4200")
    String frontendUrl;

    @ConfigProperty(name = "teca.password-reset.expiration-minutes", defaultValue = "30")
    int expirationMinutes;

    /** Intervalo mínimo entre dois links para a mesma conta. */
    @ConfigProperty(name = "teca.password-reset.resend-interval-seconds", defaultValue = "60")
    int resendIntervalSeconds;

    /**
     * Não informa se o e-mail existe: a resposta é a mesma para contas inexistentes, desativadas
     * ou que acabaram de pedir um link.
     */
    @Transactional
    public void requestReset(RequestForgotPasswordJson request) {
        var user = userDAO.getByEmail(request.email().trim());

        if (user == null || !user.isActive()) return;

        var now = Instant.now();

        if (tokenDAO.existsPendingCreatedAfter(user.getId(), now.minusSeconds(resendIntervalSeconds))) return;

        tokenDAO.invalidateByUserId(user.getId());

        var token = tokens.generate();

        var entity = new PasswordResetTokenEntity();
        entity.setUser(user);
        entity.setTokenHash(tokens.hash(token));
        entity.setExpiresAt(now.plus(Duration.ofMinutes(expirationMinutes)));
        tokenDAO.save(entity);

        notifier.send(user.getEmail(),
                frontendUrl.replaceAll("/+$", "") + "/auth/reset-password?token=" + token);
    }

    @Transactional
    public void resetPassword(RequestResetPasswordJson request) {
        if (!request.newPassword().equals(request.confirmPassword()))
            throw invalid("A confirmação não confere com a nova senha.");

        var token = tokenDAO.findByHashForUpdate(tokens.hash(request.token()))
                .filter(t -> t.getUsedAt() == null && Instant.now().isBefore(t.getExpiresAt()))
                .filter(t -> t.getUser().isActive())
                .orElseThrow(() -> invalid(INVALID_LINK));

        var user = token.getUser();
        user.setPassword(encrypter.hashPassword(request.newPassword()));

        tokenDAO.invalidateByUserId(user.getId());
    }

    private static ErrorOnValidationException invalid(String message) {
        return new ErrorOnValidationException(List.of(message));
    }
}
