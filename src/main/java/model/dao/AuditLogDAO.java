package model.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import model.dto.response.admin.ResponseAuditStatusCountJson;
import model.entity.AuditLogEntity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@ApplicationScoped
public class AuditLogDAO {

    /** Primeiro status considerado falha. */
    private static final int FIRST_FAILURE_STATUS = 400;

    @PersistenceContext
    private EntityManager em;

    /** Filtros da consulta; campos nulos são ignorados. O fim do período é inclusivo. */
    public record Criteria(
            UUID publicId,
            String controller,
            String httpMethod,
            Integer minStatus,
            Integer maxStatus,
            Boolean success,
            Boolean authenticated,
            String endpoint,
            Instant from,
            Instant to
    ) {
    }

    /** @param users usuários distintos; @param anonymous requisições sem usuário. */
    public record UserTotals(long users, long anonymous) {
    }

    public void save(AuditLogEntity log) {
        em.persist(log);
    }

    public List<AuditLogEntity> find(Criteria criteria, boolean oldestFirst, int offset, int limit) {
        var where = where(criteria);
        var direction = oldestFirst ? "ASC" : "DESC";

        // O id desempata registros do mesmo instante, mantendo a paginação estável
        var jpql = "SELECT a FROM AuditLogEntity a" + where.clause()
                + " ORDER BY a.accessedAt " + direction + ", a.id " + direction;

        return where.apply(em.createQuery(jpql, AuditLogEntity.class))
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    public long count(Criteria criteria) {
        var where = where(criteria);

        return where.apply(em.createQuery("SELECT COUNT(a) FROM AuditLogEntity a" + where.clause(), Long.class))
                .getSingleResult();
    }

    public List<ResponseAuditStatusCountJson> countByStatus(Criteria criteria) {
        var where = where(criteria);
        var jpql = "SELECT new model.dto.response.admin.ResponseAuditStatusCountJson(a.statusCode, COUNT(a))"
                + " FROM AuditLogEntity a" + where.clause()
                + " GROUP BY a.statusCode ORDER BY a.statusCode";

        return where.apply(em.createQuery(jpql, ResponseAuditStatusCountJson.class))
                .getResultList();
    }

    public UserTotals countUsers(Criteria criteria) {
        var where = where(criteria);
        var jpql = "SELECT COUNT(DISTINCT a.publicId), COUNT(a) - COUNT(a.publicId) FROM AuditLogEntity a"
                + where.clause();

        var row = where.apply(em.createQuery(jpql, Object[].class)).getSingleResult();

        return new UserTotals(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
    }

    /** Monta a cláusula WHERE apenas com os filtros informados; os valores vão sempre como parâmetros. */
    private Where where(Criteria criteria) {
        var conditions = new ArrayList<String>();
        var parameters = new HashMap<String, Object>();

        if (criteria.publicId() != null) {
            conditions.add("a.publicId = :publicId");
            parameters.put("publicId", criteria.publicId());
        }

        if (criteria.controller() != null) {
            conditions.add("LOWER(a.controller) LIKE :controller ESCAPE '!'");
            parameters.put("controller", contains(criteria.controller()));
        }

        if (criteria.httpMethod() != null) {
            conditions.add("a.httpMethod = :httpMethod");
            parameters.put("httpMethod", criteria.httpMethod());
        }

        if (criteria.minStatus() != null) {
            conditions.add("a.statusCode >= :minStatus");
            parameters.put("minStatus", criteria.minStatus());
        }

        if (criteria.maxStatus() != null) {
            conditions.add("a.statusCode <= :maxStatus");
            parameters.put("maxStatus", criteria.maxStatus());
        }

        if (criteria.success() != null) {
            conditions.add(criteria.success() ? "a.statusCode < :failure" : "a.statusCode >= :failure");
            parameters.put("failure", FIRST_FAILURE_STATUS);
        }

        if (criteria.authenticated() != null) {
            conditions.add(criteria.authenticated() ? "a.publicId IS NOT NULL" : "a.publicId IS NULL");
        }

        if (criteria.endpoint() != null) {
            conditions.add("LOWER(a.endpoint) LIKE :endpoint ESCAPE '!'");
            parameters.put("endpoint", contains(criteria.endpoint()));
        }

        if (criteria.from() != null) {
            conditions.add("a.accessedAt >= :from");
            parameters.put("from", criteria.from());
        }

        if (criteria.to() != null) {
            conditions.add("a.accessedAt <= :to");
            parameters.put("to", criteria.to());
        }

        var clause = conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);

        return new Where(clause, parameters);
    }

    /** Trecho para LIKE, tratando % e _ digitados pelo usuário como texto comum. */
    private static String contains(String value) {
        var escaped = value.toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");

        return "%" + escaped + "%";
    }

    private record Where(String clause, Map<String, Object> parameters) {

        <T> TypedQuery<T> apply(TypedQuery<T> query) {
            parameters.forEach(query::setParameter);

            return query;
        }
    }
}
