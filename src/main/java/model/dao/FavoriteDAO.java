package model.dao;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import model.entity.FavoriteEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequestScoped
public class FavoriteDAO {

    @Inject
    EntityManager em;

    public void save(FavoriteEntity favorite) {
        em.persist(favorite);
    }

    public void delete(FavoriteEntity favorite) {
        em.remove(em.contains(favorite) ? favorite : em.merge(favorite));
    }

    public List<FavoriteEntity> findByUserId(long userId) {
        return em.createQuery("""
            SELECT f FROM FavoriteEntity f
            JOIN FETCH f.product
            WHERE f.user.id = :userId
            ORDER BY f.createdAt DESC
        """, FavoriteEntity.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public List<UUID> findProductPublicIdsByUserId(long userId) {
        return em.createQuery("""
            SELECT f.product.publicId FROM FavoriteEntity f
            WHERE f.user.id = :userId
        """, UUID.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public Optional<FavoriteEntity> findByUserAndProduct(long userId, UUID productPublicId) {
        return em.createQuery("""
            SELECT f FROM FavoriteEntity f
            WHERE f.user.id = :userId AND f.product.publicId = :productPublicId
        """, FavoriteEntity.class)
                .setParameter("userId", userId)
                .setParameter("productPublicId", productPublicId)
                .getResultStream()
                .findFirst();
    }

    public long countByUserId(long userId) {
        return em.createQuery("SELECT COUNT(f) FROM FavoriteEntity f WHERE f.user.id = :userId", Long.class)
                .setParameter("userId", userId)
                .getSingleResult();
    }
}
