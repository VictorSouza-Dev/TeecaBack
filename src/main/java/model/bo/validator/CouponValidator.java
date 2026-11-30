package model.bo.validator;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import model.dao.CouponDAO;
import model.entity.CouponEntity;

import java.math.BigDecimal;
import java.util.Optional;

/** Regras para um cliente usar um cupom. */
@ApplicationScoped
public class CouponValidator {

    @Inject
    CouponDAO couponDAO;

    /**
     * @param coupon cupom encontrado pelo código, ou vazio se o código não existe.
     * @return o motivo da recusa, ou vazio se o cupom pode ser usado.
     */
    public Optional<String> findProblem(Optional<CouponEntity> coupon, long userId, BigDecimal subtotal) {
        // Cupom desativado e código inexistente têm a mesma resposta
        if (coupon.isEmpty() || !coupon.get().isActive()) return Optional.of("Cupom inválido.");

        var found = coupon.get();

        if (found.isExpired()) return Optional.of("Este cupom expirou.");

        if (subtotal.compareTo(found.getMinSubtotal()) < 0) {
            return Optional.of("Este cupom exige um subtotal mínimo de R$ "
                    + found.getMinSubtotal().toPlainString().replace('.', ',') + ".");
        }

        if (found.getMaxUses() != null && couponDAO.countUses(found.getId()) >= found.getMaxUses())
            return Optional.of("Este cupom atingiu o limite de usos.");

        if (found.isOncePerUser() && couponDAO.countUsesByUser(found.getId(), userId) > 0)
            return Optional.of("Você já usou este cupom.");

        return Optional.empty();
    }
}
