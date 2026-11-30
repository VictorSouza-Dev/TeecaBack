package model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import model.entity.CouponEntity;
import model.entity.enums.OrderStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class CouponDAO {

    /** Pedidos nestes status ocupam um uso do cupom; cancelados e estornados o devolvem. */
    private static final List<OrderStatus> USING = List.of(OrderStatus.AGUARDANDO_PAGAMENTO, OrderStatus.PAGO);

    @PersistenceContext
    private EntityManager em;

    public void save(CouponEntity coupon) {
        em.persist(coupon);
        em.flush();
    }

    public void delete(CouponEntity coupon) {
        em.remove(coupon);
    }

    public void flush() {
        em.flush();
    }

    public List<CouponEntity> findAll() {
        return em.createQuery(
                        "SELECT c FROM CouponEntity c ORDER BY c.createdAt DESC, c.id DESC", CouponEntity.class)
                .getResultList();
    }

    public Optional<CouponEntity> findByCode(String code) {
        return byCode(code).getResultStream().findFirst();
    }

    /**
     * Trava o cupom até o fim da transação, para que o limite de usos não seja ultrapassado por
     * compras simultâneas.
     */
    public Optional<CouponEntity> findByCodeForUpdate(String code) {
        return byCode(code).setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultStream().findFirst();
    }

    public Optional<CouponEntity> findByPublicIdForUpdate(UUID publicId) {
        return em.createQuery("SELECT c FROM CouponEntity c WHERE c.publicId = :publicId", CouponEntity.class)
                .setParameter("publicId", publicId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream()
                .findFirst();
    }

    public long countUses(long couponId) {
        return em.createQuery(
                        "SELECT COUNT(o) FROM OrderEntity o WHERE o.coupon.id = :couponId AND o.status IN :using",
                        Long.class)
                .setParameter("couponId", couponId)
                .setParameter("using", USING)
                .getSingleResult();
    }

    public long countUsesByUser(long couponId, long userId) {
        return em.createQuery("""
                    SELECT COUNT(o) FROM OrderEntity o
                    WHERE o.coupon.id = :couponId AND o.user.id = :userId AND o.status IN :using
                """, Long.class)
                .setParameter("couponId", couponId)
                .setParameter("userId", userId)
                .setParameter("using", USING)
                .getSingleResult();
    }

    /** Todos os pedidos que citam o cupom, em qualquer status. */
    public long countOrders(long couponId) {
        return em.createQuery("SELECT COUNT(o) FROM OrderEntity o WHERE o.coupon.id = :couponId", Long.class)
                .setParameter("couponId", couponId)
                .getSingleResult();
    }

    private TypedQuery<CouponEntity> byCode(String code) {
        return em.createQuery("SELECT c FROM CouponEntity c WHERE c.code = :code", CouponEntity.class)
                .setParameter("code", code);
    }
}
