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

    /** Pedidos de outros usuários são tratados como inexistentes. */
    public Optional<OrderEntity> findByPublicIdAndUserId(UUID publicId, long userId) {
        return em.createQuery(
                        "SELECT o FROM OrderEntity o WHERE o.publicId = :publicId AND o.user.id = :userId",
                        OrderEntity.class)
                .setParameter("publicId", publicId)
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst();
    }

    /**
     * Como {@link #findByPublicIdAndUserId}, travando o pedido até o fim da transação:
     * pagamentos e cancelamentos simultâneos do mesmo pedido são executados um de cada vez.
     * Deve ser a primeira leitura do pedido na transação, para trazer o estado atual.
     */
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

    /** Para operações da loja, sem restrição de proprietário. Trava o pedido como o método acima. */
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

    /** Todos os pedidos com o proprietário (visão administrativa). */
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

    /** Identificadores dos produtos do pedido, sem carregar os itens. */
    public List<Long> findProductIds(long orderId) {
        return em.createQuery(
                        "SELECT i.product.id FROM OrderItemEntity i WHERE i.order.id = :orderId", Long.class)
                .setParameter("orderId", orderId)
                .getResultList();
    }

    /** Em quantos itens de pedido o produto aparece. */
    public long countByProductId(long productId) {
        return em.createQuery(
                        "SELECT COUNT(i) FROM OrderItemEntity i WHERE i.product.id = :productId", Long.class)
                .setParameter("productId", productId)
                .getSingleResult();
    }
}
