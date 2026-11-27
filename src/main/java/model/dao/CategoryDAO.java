package model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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

    public boolean existsByName(String normalizedName){
        var count = em.createQuery(
                "SELECT COUNT(c) FROM CategoryEntity c WHERE LOWER(c.name) = :name",
                long.class
        )
        .setParameter("name", normalizedName)
        .getSingleResult();

        return count > 0;
    }

    public List<CategoryEntity> findAll(){
        return em.createQuery("SELECT c FROM CategoryEntity c", CategoryEntity.class).getResultList();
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


}
