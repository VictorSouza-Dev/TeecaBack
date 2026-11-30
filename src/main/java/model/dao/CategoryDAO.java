package model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.dto.response.admin.ResponseCategoryCountJson;
import model.entity.CategoryEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class CategoryDAO {

    @PersistenceContext
    private EntityManager em;

    public CategoryEntity save(CategoryEntity request){
        em.persist(request);
        return request;
    }

    public List<CategoryEntity> findAll(){
        return em.createQuery("SELECT c FROM CategoryEntity c", CategoryEntity.class).getResultList();
    }

    public Optional<CategoryEntity> findByName(String name) {
        return em.createQuery("SELECT c FROM CategoryEntity c WHERE c.name = :name", CategoryEntity.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }

    public Optional<CategoryEntity> findByPublicId(UUID publicId) {
        return em.createQuery(
                        "SELECT c FROM CategoryEntity c WHERE c.publicId = :publicId",
                        CategoryEntity.class
                )
                .setParameter("publicId", publicId)
                .getResultStream()
                .findFirst();
    }

    public List<ResponseCategoryCountJson> findAllWithProductCount() {
        return em.createQuery("""
                    SELECT new model.dto.response.admin.ResponseCategoryCountJson(
                        c.publicId, c.name, c.createdAt, COUNT(p))
                    FROM CategoryEntity c
                    LEFT JOIN c.products p
                    GROUP BY c.publicId, c.name, c.createdAt
                    ORDER BY c.name
                """, ResponseCategoryCountJson.class)
                .getResultList();
    }

    public long countProducts(long categoryId) {
        return em.createQuery(
                        "SELECT COUNT(p) FROM ProductEntity p JOIN p.categories c WHERE c.id = :categoryId",
                        Long.class
                )
                .setParameter("categoryId", categoryId)
                .getSingleResult();
    }

    public void delete(CategoryEntity category) {
        em.remove(em.contains(category) ? category : em.merge(category));
    }
}
