package model.dao;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import model.entity.UserEntity;
import model.entity.enums.UserRole;

import java.util.List;
import java.util.UUID;

@RequestScoped
public class UserDAO {
    @Inject
    EntityManager em;

    public boolean existsByEmail(String email) {

        String query = "SELECT COUNT(u) FROM UserEntity u WHERE u.email = :email";

        long result = em.createQuery(query, Long.class)
                .setParameter("email", email)
                .getSingleResult();

        return result > 0;
    }

    public boolean existsByEmailIgnoreCase(String email) {
        return em.createQuery(
                        "SELECT COUNT(u) FROM UserEntity u WHERE LOWER(u.email) = LOWER(:email)", Long.class)
                .setParameter("email", email)
                .getSingleResult() > 0;
    }

    public UserEntity getByEmail(String email){

        var query = "SELECT u FROM UserEntity u WHERE u.email = :email";

        return em.createQuery(query, UserEntity.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public UserEntity getByUUID(UUID publicId) {
        String query = "SELECT u FROM UserEntity u WHERE u.publicId = :publicId";

        return em.createQuery(query, UserEntity.class)
                .setParameter("publicId", publicId)
                .getResultStream()
                .findFirst()
                .orElse(null);

    }

    public boolean existsByRole(UserRole role) {
        String query = "SELECT COUNT(u) FROM UserEntity u WHERE u.role = :role";

        long result = em.createQuery(query, Long.class)
                .setParameter("role", role)
                .getSingleResult();

        return result > 0;
    }

    @Transactional
    public void save(UserEntity user) {
        em.persist(user);
    }

    public List<UserEntity> findAll() {
        return em.createQuery("SELECT u FROM UserEntity u ORDER BY u.name, u.id", UserEntity.class)
                .getResultList();
    }

    public boolean existsByEmailAndIdNot(String email, long userId) {
        return em.createQuery(
                        "SELECT COUNT(u) FROM UserEntity u WHERE LOWER(u.email) = LOWER(:email) AND u.id <> :id",
                        Long.class
                )
                .setParameter("email", email)
                .setParameter("id", userId)
                .getSingleResult() > 0;
    }

    public void flush() {
        em.flush();
    }
}
