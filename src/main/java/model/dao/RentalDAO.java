package model.dao;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import model.entity.RentalEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequestScoped
public class RentalDAO {

    @Inject
    EntityManager em;

    public void save(RentalEntity rental) {
        em.persist(rental);
    }

    public List<RentalEntity> findCartsByUserId(long userId) {
        return em.createQuery(
                        "SELECT r FROM RentalEntity r WHERE r.user.id = :userId", RentalEntity.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public void delete(RentalEntity rental) {
        em.remove(em.contains(rental) ? rental : em.merge(rental));
    }

    public RentalEntity getByPublicId(UUID publicId) {
            return em.createQuery("""
                SELECT DISTINCT r
                FROM RentalEntity r
                LEFT JOIN FETCH r.products ri
                LEFT JOIN FETCH ri.product
                WHERE r.publicId = :publicId
                """, RentalEntity.class)
                    .setParameter("publicId", publicId)
                    .getSingleResult();
    }

    @Transactional
    public RentalEntity update(RentalEntity rental) {
        return em.merge(rental);
    }

    public List<RentalEntity> findCartsByUserPublicId(UUID userPublicId) {
        return em.createQuery("""
            SELECT DISTINCT r
            FROM RentalEntity r
            LEFT JOIN FETCH r.products p
            LEFT JOIN FETCH p.product
            WHERE r.user.publicId = :userPublicId
            """, RentalEntity.class)
                .setParameter("userPublicId", userPublicId)
                .getResultList();
    }

    public long countByProductId(long productId) {
        return em.createQuery(
                        "SELECT COUNT(rp) FROM RentalProductEntity rp WHERE rp.product.id = :productId", Long.class)
                .setParameter("productId", productId)
                .getSingleResult();
    }
}
