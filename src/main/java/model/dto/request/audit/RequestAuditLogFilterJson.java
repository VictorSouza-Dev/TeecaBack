package model.dto.request.audit;

import lombok.Data;
import org.jboss.resteasy.reactive.RestQuery;

/**
 * Parâmetros de consulta da auditoria. São recebidos como texto para que um valor inválido
 * resulte em 400 com uma mensagem clara (a validação fica em AdminAuditLogBO).
 */
@Data
public class RequestAuditLogFilterJson {

    /** Identificador público do usuário. */
    @RestQuery
    public String publicId;

    /** Parte do nome da controller. */
    @RestQuery
    public String controller;

    @RestQuery
    public String httpMethod;

    /** Um código (404) ou uma classe (4xx). */
    @RestQuery
    public String status;

    /** true: status menor que 400. */
    @RestQuery
    public String success;

    /** false: somente acessos anônimos. */
    @RestQuery
    public String authenticated;

    /** Parte do caminho acessado. */
    @RestQuery
    public String endpoint;

    /** Início do período, em ISO-8601 (ex.: 2026-01-31T12:00:00Z). */
    @RestQuery
    public String from;

    /** Fim do período (inclusivo), em ISO-8601. */
    @RestQuery
    public String to;

    /** "recent" (padrão) ou "oldest". */
    @RestQuery
    public String sort;

    /** Começa em 0. */
    @RestQuery
    public String page;

    /** De 1 a 100; padrão 20. */
    @RestQuery
    public String size;
}
