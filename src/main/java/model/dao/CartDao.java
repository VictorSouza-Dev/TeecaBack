package model.dao;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import model.entity.CartEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RequestScoped
public class CartDao {

    @Inject
    EntityManager em;

    public CartEntity save(CartEntity cart){
        em.persist(cart);
        em.flush();

        return cart;
    }

    public Optional<CartEntity> findByPublicId(UUID publicId){
        return  em.createQuery("SELECT c FROM CartEntity c WHERE c.publicId = :publicId", CartEntity.class)
                .setParameter("publicId", publicId)
                .getResultStream()
                .findFirst();
    }

    /**
     * Busca o carrinho somente se ele pertencer ao usuário informado.
     * Carrinhos de outros usuários são tratados como inexistentes.
     */
    public Optional<CartEntity> findByPublicIdAndUserId(UUID publicId, long userId){
        return em.createQuery("""
            SELECT DISTINCT c FROM CartEntity c
            LEFT JOIN FETCH c.products cp
            LEFT JOIN FETCH cp.product
            WHERE c.publicId = :publicId AND c.user.id = :userId
        """, CartEntity.class)
                .setParameter("publicId", publicId)
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst();
    }

    /**
     * Trava o carrinho até o fim da transação, sem carregar os itens: eles são lidos depois,
     * já com o estado atual.
     */
    public Optional<CartEntity> findByPublicIdAndUserIdForUpdate(UUID publicId, long userId){
        return em.createQuery(
                        "SELECT c FROM CartEntity c WHERE c.publicId = :publicId AND c.user.id = :userId",
                        CartEntity.class)
                .setParameter("publicId", publicId)
                .setParameter("userId", userId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream()
                .findFirst();
    }

    /** Identificadores dos produtos do carrinho, sem carregar os itens. */
    public List<Long> findProductIds(long cartId){
        return em.createQuery(
                        "SELECT cp.product.id FROM CartProductEntity cp WHERE cp.cart.id = :cartId", Long.class)
                .setParameter("cartId", cartId)
                .getResultList();
    }

    public List<CartEntity> getByUserId(long userId){
        return em.createQuery("""
            SELECT DISTINCT c FROM CartEntity c
            LEFT JOIN FETCH c.products cp
            LEFT JOIN FETCH cp.product
            WHERE c.user.id = :userId
            ORDER BY c.createdAt
        """, CartEntity.class)
            .setParameter("userId", userId)
            .getResultList();
    }

    /** Verifica se o usuário já tem um carrinho com esse nome (ignorando maiúsculas/minúsculas). */
    public boolean existsByUserIdAndName(long userId, String name, UUID ignoredCartPublicId){
        var jpql = "SELECT COUNT(c) FROM CartEntity c WHERE c.user.id = :userId AND LOWER(c.name) = LOWER(:name)"
                + (ignoredCartPublicId != null ? " AND c.publicId <> :ignored" : "");

        var query = em.createQuery(jpql, Long.class)
                .setParameter("userId", userId)
                .setParameter("name", name);

        if (ignoredCartPublicId != null)
            query.setParameter("ignored", ignoredCartPublicId);

        return query.getSingleResult() > 0;
    }

    public CartEntity update(CartEntity cart){
        var managed = em.contains(cart) ? cart : em.merge(cart);
        em.flush();

        return managed;
    }

    public void delete(CartEntity cart){
        em.remove(em.contains(cart) ? cart : em.merge(cart));
    }

    /** Todos os carrinhos com proprietário e itens (visão administrativa). */
    public List<CartEntity> findAllWithDetails(){
        return em.createQuery("""
            SELECT DISTINCT c FROM CartEntity c
            JOIN FETCH c.user
            LEFT JOIN FETCH c.products cp
            LEFT JOIN FETCH cp.product
            ORDER BY c.createdAt DESC
        """, CartEntity.class)
                .getResultList();
    }

    public Optional<CartEntity> findByPublicIdWithDetails(UUID publicId){
        return em.createQuery("""
            SELECT DISTINCT c FROM CartEntity c
            JOIN FETCH c.user
            LEFT JOIN FETCH c.products cp
            LEFT JOIN FETCH cp.product
            WHERE c.publicId = :publicId
        """, CartEntity.class)
                .setParameter("publicId", publicId)
                .getResultStream()
                .findFirst();
    }

    /** Quantidade de carrinhos de cada usuário (id do usuário -> total). */
    public Map<Long, Long> countGroupedByUserId(){
        return em.createQuery("SELECT c.user.id, COUNT(c) FROM CartEntity c GROUP BY c.user.id", Object[].class)
                .getResultStream()
                .collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));
    }

    /** Em quantos carrinhos o produto aparece. */
    public long countByProductId(long productId){
        return em.createQuery(
                        "SELECT COUNT(cp) FROM CartProductEntity cp WHERE cp.product.id = :productId", Long.class)
                .setParameter("productId", productId)
                .getSingleResult();
    }
}
