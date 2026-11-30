package model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.dto.response.admin.ResponseBestSellerJson;
import model.dto.response.admin.ResponseFavoriteCountJson;
import model.dto.response.admin.ResponsePaymentMethodSalesJson;
import model.entity.ProductEntity;
import model.entity.enums.OrderStatus;
import model.entity.enums.PaymentStatus;
import model.entity.enums.UserRole;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Consultas agregadas usadas pelos indicadores do painel administrativo. */
@ApplicationScoped
public class DashboardDAO {

    @PersistenceContext
    private EntityManager em;

    public long countProducts() {
        return count("SELECT COUNT(p) FROM ProductEntity p");
    }

    public long countStockUnits() {
        return count("SELECT COALESCE(SUM(p.quantity), 0) FROM ProductEntity p");
    }

    public double stockValue() {
        return em.createQuery(
                        "SELECT COALESCE(SUM(p.price * p.quantity), 0.0) FROM ProductEntity p", Double.class)
                .getSingleResult();
    }

    public long countOutOfStock() {
        return count("SELECT COUNT(p) FROM ProductEntity p WHERE p.quantity <= 0");
    }

    public long countLowStock(int threshold) {
        return em.createQuery(
                        "SELECT COUNT(p) FROM ProductEntity p WHERE p.quantity <= :threshold", Long.class)
                .setParameter("threshold", threshold)
                .getSingleResult();
    }

    public List<ProductEntity> findLowStock(int threshold, int limit) {
        return em.createQuery("""
                    SELECT p FROM ProductEntity p
                    WHERE p.quantity <= :threshold
                    ORDER BY p.quantity, p.name
                """, ProductEntity.class)
                .setParameter("threshold", threshold)
                .setMaxResults(limit)
                .getResultList();
    }

    public List<ProductEntity> findRecentProducts(int limit) {
        return em.createQuery(
                        "SELECT p FROM ProductEntity p ORDER BY p.createdAt DESC, p.id DESC", ProductEntity.class)
                .setMaxResults(limit)
                .getResultList();
    }

    public long countCategories() {
        return count("SELECT COUNT(c) FROM CategoryEntity c");
    }

    public long countUsers() {
        return count("SELECT COUNT(u) FROM UserEntity u");
    }

    public long countActiveUsers() {
        return count("SELECT COUNT(u) FROM UserEntity u WHERE u.active = true");
    }

    public long countUsersByRole(UserRole role) {
        return em.createQuery("SELECT COUNT(u) FROM UserEntity u WHERE u.role = :role", Long.class)
                .setParameter("role", role)
                .getSingleResult();
    }

    public long countCarts() {
        return count("SELECT COUNT(c) FROM CartEntity c");
    }

    public long countCartsWithItems() {
        return count("SELECT COUNT(DISTINCT cp.cart.id) FROM CartProductEntity cp");
    }

    public long countCartUnits() {
        return count("SELECT COALESCE(SUM(cp.quantity), 0) FROM CartProductEntity cp");
    }

    public long countFavorites() {
        return count("SELECT COUNT(f) FROM FavoriteEntity f");
    }

    public List<ResponseFavoriteCountJson> findMostFavorited(int limit) {
        return em.createQuery("""
                    SELECT new model.dto.response.admin.ResponseFavoriteCountJson(p.publicId, p.name, COUNT(f))
                    FROM FavoriteEntity f
                    JOIN f.product p
                    GROUP BY p.publicId, p.name
                    ORDER BY COUNT(f) DESC, p.name
                """, ResponseFavoriteCountJson.class)
                .setMaxResults(limit)
                .getResultList();
    }

    /** Quantidade e soma dos pedidos de um status. */
    public record StatusTotals(OrderStatus status, long orders, BigDecimal amount) {
    }

    public List<StatusTotals> orderTotalsByStatus() {
        return em.createQuery(
                        "SELECT o.status, COUNT(o), SUM(o.total) FROM OrderEntity o GROUP BY o.status",
                        Object[].class)
                .getResultStream()
                .map(row -> new StatusTotals((OrderStatus) row[0], (Long) row[1], (BigDecimal) row[2]))
                .toList();
    }

    /** Soma dos pagamentos aprovados (e não estornados) desde o instante informado. */
    public BigDecimal revenueSince(Instant since) {
        return em.createQuery("""
                    SELECT COALESCE(SUM(p.amount), 0) FROM PaymentEntity p
                    WHERE p.status = :status AND p.paidAt >= :since
                """, BigDecimal.class)
                .setParameter("status", PaymentStatus.APROVADO)
                .setParameter("since", since)
                .getSingleResult();
    }

    public long countUnitsSold() {
        return em.createQuery(
                        "SELECT COALESCE(SUM(i.quantity), 0) FROM OrderItemEntity i WHERE i.order.status = :status",
                        Long.class)
                .setParameter("status", OrderStatus.PAGO)
                .getSingleResult();
    }

    public List<ResponseBestSellerJson> findBestSellers(int limit) {
        return em.createQuery("""
                    SELECT new model.dto.response.admin.ResponseBestSellerJson(
                        p.publicId, p.name, SUM(i.quantity), SUM(i.subtotal))
                    FROM OrderItemEntity i
                    JOIN i.product p
                    WHERE i.order.status = :status
                    GROUP BY p.publicId, p.name
                    ORDER BY SUM(i.quantity) DESC, p.name
                """, ResponseBestSellerJson.class)
                .setParameter("status", OrderStatus.PAGO)
                .setMaxResults(limit)
                .getResultList();
    }

    public List<ResponsePaymentMethodSalesJson> salesByPaymentMethod() {
        return em.createQuery("""
                    SELECT new model.dto.response.admin.ResponsePaymentMethodSalesJson(
                        p.method, COUNT(p), SUM(p.amount))
                    FROM PaymentEntity p
                    WHERE p.status = :status
                    GROUP BY p.method
                    ORDER BY SUM(p.amount) DESC
                """, ResponsePaymentMethodSalesJson.class)
                .setParameter("status", PaymentStatus.APROVADO)
                .getResultList();
    }

    private long count(String jpql) {
        return em.createQuery(jpql, Long.class).getSingleResult();
    }
}
