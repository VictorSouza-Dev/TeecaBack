package model.bo.admin;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.AuditLogDAO;
import model.dto.request.audit.RequestAuditLogFilterJson;
import model.dto.response.admin.ResponseAuditClearJson;
import model.dto.response.admin.ResponseAuditLogPageJson;
import model.dto.response.admin.ResponseAuditStatusCountJson;
import model.dto.response.admin.ResponseAuditSummaryJson;
import model.mapper.AdminMapper;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.logging.Logger;
import shared.exceptions.ErrorOnValidationException;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@RequestScoped
public class AdminAuditLogBO {

    private static final Logger LOG = Logger.getLogger(AdminAuditLogBO.class);
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final Pattern STATUS_CODE = Pattern.compile("[1-5]\\d{2}");
    private static final Pattern STATUS_CLASS = Pattern.compile("[1-5][xX]{2}");
    private static final Instant MIN_DATE = Instant.parse("0001-01-01T00:00:00Z");
    private static final Instant MAX_DATE = Instant.parse("9999-12-31T23:59:59Z");

    @Inject AuditLogDAO auditLogDAO;
    @Inject AdminMapper adminMapper;
    @Inject JsonWebToken jwt;

    @Transactional
    public ResponseAuditClearJson clear() {
        var deleted = auditLogDAO.deleteAll();

        LOG.warnf("Auditoria apagada pelo usuário %s: %d registro(s).", jwt.<String>getClaim("uuid"), deleted);

        return new ResponseAuditClearJson(deleted);
    }

    @Transactional
    public ResponseAuditLogPageJson findPage(RequestAuditLogFilterJson filter) {
        var errors = new ArrayList<String>();
        var criteria = toCriteria(filter, errors);

        var sort = text(filter.sort);
        if (sort != null && !sort.equals("recent") && !sort.equals("oldest"))
            errors.add("A ordenação deve ser \"recent\" ou \"oldest\".");

        int page = integer(filter.page, 0, 0, Integer.MAX_VALUE / MAX_PAGE_SIZE,
                "A página deve ser um número a partir de 0.", errors);
        int size = integer(filter.size, DEFAULT_PAGE_SIZE, 1, MAX_PAGE_SIZE,
                "O tamanho da página deve estar entre 1 e " + MAX_PAGE_SIZE + ".", errors);

        throwIfAny(errors);

        var total = auditLogDAO.count(criteria);
        var items = auditLogDAO.find(criteria, "oldest".equals(sort), page * size, size)
                .stream()
                .map(adminMapper::toAuditLog)
                .toList();

        return new ResponseAuditLogPageJson(items, page, size, total, (total + size - 1) / size);
    }

    @Transactional
    public ResponseAuditSummaryJson summary(RequestAuditLogFilterJson filter) {
        var errors = new ArrayList<String>();
        var criteria = toCriteria(filter, errors);

        throwIfAny(errors);

        var byStatus = auditLogDAO.countByStatus(criteria);
        var users = auditLogDAO.countUsers(criteria);
        long total = byStatus.stream().mapToLong(ResponseAuditStatusCountJson::total).sum();
        long successes = byStatus.stream()
                .filter(item -> item.statusCode() < 400)
                .mapToLong(ResponseAuditStatusCountJson::total)
                .sum();

        return new ResponseAuditSummaryJson(
                total, successes, total - successes, users.users(), users.anonymous(), byStatus);
    }

    private AuditLogDAO.Criteria toCriteria(RequestAuditLogFilterJson filter, List<String> errors) {
        UUID publicId = null;
        var userText = text(filter.publicId);

        if (userText != null) {
            try {
                publicId = UUID.fromString(userText);
            } catch (IllegalArgumentException ex) {
                errors.add("O identificador do usuário é inválido.");
            }
        }

        Integer minStatus = null;
        Integer maxStatus = null;
        var status = text(filter.status);

        if (status != null) {
            if (STATUS_CODE.matcher(status).matches()) {
                minStatus = maxStatus = Integer.valueOf(status);
            } else if (STATUS_CLASS.matcher(status).matches()) {
                minStatus = Character.digit(status.charAt(0), 10) * 100;
                maxStatus = minStatus + 99;
            } else {
                errors.add("O status deve ser um código, como 404, ou uma classe, como 4xx.");
            }
        }

        var httpMethod = text(filter.httpMethod);
        var from = instant(filter.from, "A data inicial é inválida.", errors);
        var to = instant(filter.to, "A data final é inválida.", errors);

        if (from != null && to != null && from.isAfter(to))
            errors.add("A data inicial deve ser anterior à data final.");

        return new AuditLogDAO.Criteria(
                publicId,
                text(filter.controller),
                httpMethod == null ? null : httpMethod.toUpperCase(Locale.ROOT),
                minStatus,
                maxStatus,
                bool(filter.success, "O filtro de resultado deve ser true ou false.", errors),
                bool(filter.authenticated, "O filtro de acesso deve ser true ou false.", errors),
                text(filter.endpoint),
                text(filter.clientIp),
                from,
                to
        );
    }

    private static String text(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static Boolean bool(String value, String message, List<String> errors) {
        var text = text(value);

        if (text == null) return null;
        if (text.equals("true")) return true;
        if (text.equals("false")) return false;

        errors.add(message);
        return null;
    }

    private static Instant instant(String value, String message, List<String> errors) {
        var text = text(value);

        if (text == null) return null;

        try {
            var instant = Instant.parse(text);

            if (!instant.isBefore(MIN_DATE) && !instant.isAfter(MAX_DATE)) return instant;
        } catch (DateTimeParseException ignored) {
        }

        errors.add(message);
        return null;
    }

    private static int integer(String value, int defaultValue, int min, int max,
                               String message, List<String> errors) {
        var text = text(value);

        if (text == null) return defaultValue;

        try {
            int number = Integer.parseInt(text);

            if (number >= min && number <= max) return number;
        } catch (NumberFormatException ignored) {
        }

        errors.add(message);
        return defaultValue;
    }

    private static void throwIfAny(List<String> errors) {
        if (!errors.isEmpty()) throw new ErrorOnValidationException(errors);
    }
}
