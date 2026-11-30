package model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import model.entity.PasswordResetTokenEntity;

import java.time.Instant;
import java.util.Optional;

@ApplicationScoped
public class PasswordResetTokenDAO {

    @PersistenceContext
    private EntityManager em;

    public void save(PasswordResetTokenEntity token) {
        em.persist(token);
    }

    /** Trava o token: o mesmo link não pode ser usado por duas requisições simultâneas. */
    public Optional<PasswordResetTokenEntity> findByHashForUpdate(String tokenHash) {
        return em.createQuery(
                        "SELECT t FROM PasswordResetTokenEntity t WHERE t.tokenHash = :hash",
                        PasswordResetTokenEntity.class)
                .setParameter("hash", tokenHash)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream()
                .findFirst();
    }

    public boolean existsPendingCreatedAfter(long userId, Instant instant) {
        return em.createQuery("""
                    SELECT COUNT(t) FROM PasswordResetTokenEntity t
                    WHERE t.user.id = :userId AND t.usedAt IS NULL AND t.createdAt > :instant
                """, Long.class)
                .setParameter("userId", userId)
                .setParameter("instant", instant)
                .getSingleResult() > 0;
    }

    /** Invalida todos os links ainda não usados do usuário. */
    public void invalidateByUserId(long userId) {
        em.createQuery("""
                    UPDATE PasswordResetTokenEntity t SET t.usedAt = :now
                    WHERE t.user.id = :userId AND t.usedAt IS NULL
                """)
                .setParameter("now", Instant.now())
                .setParameter("userId", userId)
                .executeUpdate();
    }
}
