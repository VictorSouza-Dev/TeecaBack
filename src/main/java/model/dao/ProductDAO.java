package model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import model.entity.CategoryEntity;
import model.entity.ProductEntity;

import java.util.Collection;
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
        return em.createQuery("""
            SELECT DISTINCT p FROM ProductEntity p
            LEFT JOIN FETCH p.categories
            ORDER BY p.name
        """, ProductEntity.class)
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

    public boolean existsBySku(String sku) {
        return em.createQuery("SELECT COUNT(p) FROM ProductEntity p WHERE p.sku = :sku", Long.class)
                .setParameter("sku", sku)
                .getSingleResult() > 0;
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

    /**
     * Trava os produtos até o fim da transação. A ordem fixa (por id) evita que duas compras
     * simultâneas fiquem esperando uma pela outra.
     */
    public List<ProductEntity> findByIdsForUpdate(Collection<Long> ids) {
        return em.createQuery("SELECT p FROM ProductEntity p WHERE p.id IN :ids ORDER BY p.id",
                        ProductEntity.class)
                .setParameter("ids", ids)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
    }

    public boolean existsBySkuAndPublicIdNot(String sku, UUID publicId) {
        return em.createQuery(
                        "SELECT COUNT(p) FROM ProductEntity p WHERE p.sku = :sku AND p.publicId <> :publicId",
                        Long.class
                )
                .setParameter("sku", sku)
                .setParameter("publicId", publicId)
                .getSingleResult() > 0;
    }

    /** Produtos de uma categoria, já com todas as categorias de cada um. */
    public List<ProductEntity> findByCategoryId(long categoryId) {
        return em.createQuery("""
            SELECT DISTINCT p FROM ProductEntity p
            LEFT JOIN FETCH p.categories
            WHERE p.id IN (
                SELECT p2.id FROM ProductEntity p2 JOIN p2.categories c WHERE c.id = :categoryId
            )
            ORDER BY p.name
        """, ProductEntity.class)
                .setParameter("categoryId", categoryId)
                .getResultList();
    }
}
