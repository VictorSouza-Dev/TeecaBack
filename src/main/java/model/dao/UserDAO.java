package model.dao;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import model.entity.UserEntity;

import java.util.UUID;

@RequestScoped
public class UserDAO {
    @Inject
    EntityManager em;

    public boolean existActiveUserByEmail(String email) {

        String query = "SELECT COUNT(u) FROM UserEntity u WHERE u.email = :email AND u.active = true";

        long result = em.createQuery(query, Long.class)
                .setParameter("email", email)
                .getSingleResult();

        return result > 0;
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

    @Transactional
    public void save(UserEntity user) {
        em.persist(user);
    }
}
