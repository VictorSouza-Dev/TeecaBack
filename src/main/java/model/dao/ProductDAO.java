package model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.entity.CategoryEntity;
import model.entity.ProductEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ProductDAO {

    @PersistenceContext
    private EntityManager em;

    public void save(ProductEntity item) {
        em.persist(item);
    }

    public ProductEntity findById(Long id) {
        return em.find(ProductEntity.class, id);
    }

    public List<ProductEntity> findAll() {
        return em.createQuery("SELECT i FROM ProductEntity i", ProductEntity.class)
                .getResultList();
    }

    public Optional<ProductEntity> findByPublicId(UUID publicId) {
        return em.createQuery("SELECT p FROM ProductEntity p WHERE p.publicId = :publicId",
                ProductEntity.class
                )
                .setParameter("publicId", publicId)
                .getResultStream()
                .findFirst();
    }

    public void update(ProductEntity item) {
        em.merge(item);
    }

    public void delete(ProductEntity item) {
        if (!em.contains(item)) {
            item = em.merge(item);
        }
        em.remove(item);
    }

    public List<ProductEntity> findByPublicIds(List<UUID> publicIds){
        return em.createQuery("""
            SELECT p FROM ProductEntity p
            WHERE p.publicId IN :publicIds
        """, ProductEntity.class)
                .setParameter("publicIds", publicIds)
                .getResultList();
    }
}