package model.dao;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import model.entity.CartEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequestScoped
public class CartDao {

    @Inject
    EntityManager em;

    public CartEntity save(CartEntity cart){
        em.persist(cart);

        return cart;
    }

    public Optional<CartEntity> findByPublicId(UUID publicId){
        return  em.createQuery("SELECT c FROM CartEntity c WHERE c.publicId = :publicId", CartEntity.class)
                .setParameter("publicId", publicId)
                .getResultStream()
                .findFirst();
    }

    public List<CartEntity> getByUserId(long userId){
        return em.createQuery("""
            SELECT c FROM CartEntity c
            LEFT JOIN FETCH CartProductEntity cp
            ON c.id = cp.cart.id
            WHERE c.user.id = :userId
        """, CartEntity.class)
            .setParameter("userId", userId)
            .getResultList();
    }
}
