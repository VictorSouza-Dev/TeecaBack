package model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.entity.ItemEntity;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ItemDAO {

    @PersistenceContext
    private EntityManager em;

    public void save(ItemEntity item) {
        em.persist(item);
    }

    public ItemEntity findById(Long id) {
        return em.find(ItemEntity.class, id);
    }

    public List<ItemEntity> findAll() {
        return em.createQuery("SELECT i FROM ItemEntity i", ItemEntity.class)
                .getResultList();
    }

    public ItemEntity getByUUID(UUID publicId) {

        return em.createQuery("SELECT i FROM ItemEntity i WHERE i.publicId = :publicId", ItemEntity.class)
            .setParameter("publicId", publicId)
            .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public void update(ItemEntity item) {
        em.merge(item);
    }

    public void delete(ItemEntity item) {
        if (!em.contains(item)) {
            item = em.merge(item);
        }
        em.remove(item);
    }
}