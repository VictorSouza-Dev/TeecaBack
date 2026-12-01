package model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import model.entity.OrderEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class OrderDAO {

    @PersistenceContext
    private EntityManager em;

    public void save(OrderEntity order) {
        em.persist(order);
        em.flush();
    }

    public void flush() {
        em.flush();
    }

    public Optional<OrderEntity> findByPublicIdAndUserId(UUID publicId, long userId) {
        return em.createQuery(
                        "SELECT o FROM OrderEntity o WHERE o.publicId = :publicId AND o.user.id = :userId",
                        OrderEntity.class)
                .setParameter("publicId", publicId)
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst();
    }

    public Optional<OrderEntity> findByPublicIdAndUserIdForUpdate(UUID publicId, long userId) {
        return em.createQuery(
                        "SELECT o FROM OrderEntity o WHERE o.publicId = :publicId AND o.user.id = :userId",
                        OrderEntity.class)
                .setParameter("publicId", publicId)
                .setParameter("userId", userId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream()
                .findFirst();
    }

    public Optional<OrderEntity> findByPublicIdForUpdate(UUID publicId) {
        return em.createQuery("SELECT o FROM OrderEntity o WHERE o.publicId = :publicId", OrderEntity.class)
                .setParameter("publicId", publicId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream()
                .findFirst();
    }

    public List<OrderEntity> findByUserId(long userId) {
        return em.createQuery("""
                    SELECT o FROM OrderEntity o
                    WHERE o.user.id = :userId
                    ORDER BY o.createdAt DESC, o.id DESC
                """, OrderEntity.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public List<OrderEntity> findAllWithUser() {
        return em.createQuery("""
                    SELECT o FROM OrderEntity o
                    JOIN FETCH o.user
                    ORDER BY o.createdAt DESC, o.id DESC
                """, OrderEntity.class)
                .getResultList();
    }

    public Optional<OrderEntity> findByPublicIdWithUser(UUID publicId) {
        return em.createQuery(
                        "SELECT o FROM OrderEntity o JOIN FETCH o.user WHERE o.publicId = :publicId",
                        OrderEntity.class)
                .setParameter("publicId", publicId)
                .getResultStream()
                .findFirst();
    }

    public List<Long> findProductIds(long orderId) {
        return em.createQuery(
                        "SELECT i.product.id FROM OrderItemEntity i WHERE i.order.id = :orderId", Long.class)
                .setParameter("orderId", orderId)
                .getResultList();
    }

    public long countByProductId(long productId) {
        return em.createQuery(
                        "SELECT COUNT(i) FROM OrderItemEntity i WHERE i.product.id = :productId", Long.class)
                .setParameter("productId", productId)
                .getSingleResult();
    }
}
