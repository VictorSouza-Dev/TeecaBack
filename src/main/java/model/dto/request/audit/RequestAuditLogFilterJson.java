package model.dto.request.audit;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.jboss.resteasy.reactive.RestQuery;

/*
 * Todos os filtros são opcionais: cada padrão aceita vazio e espaços nas pontas, que o
 * AdminAuditLogBO descarta. Intervalos (página, tamanho, datas) continuam conferidos no BO.
 */
@Data
public class RequestAuditLogFilterJson {

    @RestQuery
    @Pattern(regexp = "\\s*([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})?\\s*",
            message = "O identificador do usuário é inválido.")
    public String publicId;

    @RestQuery
    @Size(max = 255, message = "O controlador deve ter no máximo 255 caracteres.")
    public String controller;

    @RestQuery
    @Pattern(regexp = "(?i)\\s*(GET|HEAD|POST|PUT|PATCH|DELETE|OPTIONS)?\\s*",
            message = "O método HTTP é inválido.")
    public String httpMethod;

    @RestQuery
    @Pattern(regexp = "\\s*([1-5]\\d{2}|[1-5][xX]{2})?\\s*",
            message = "O status deve ser um código, como 404, ou uma classe, como 4xx.")
    public String status;

    @RestQuery
    @Pattern(regexp = "\\s*(true|false)?\\s*", message = "O filtro de resultado deve ser true ou false.")
    public String success;

    @RestQuery
    @Pattern(regexp = "\\s*(true|false)?\\s*", message = "O filtro de acesso deve ser true ou false.")
    public String authenticated;

    @RestQuery
    @Size(max = 2048, message = "O endpoint deve ter no máximo 2048 caracteres.")
    public String endpoint;

    @RestQuery
    @Pattern(regexp = "\\s*([0-9A-Fa-f.:]{2,45})?\\s*", message = "O IP é inválido.")
    public String clientIp;

    @RestQuery
    @Size(max = 64, message = "A data inicial é inválida.")
    public String from;

    @RestQuery
    @Size(max = 64, message = "A data final é inválida.")
    public String to;

    @RestQuery
    @Pattern(regexp = "\\s*(recent|oldest)?\\s*", message = "A ordenação deve ser \"recent\" ou \"oldest\".")
    public String sort;

    @RestQuery
    @Pattern(regexp = "\\s*\\d{0,9}\\s*", message = "A página deve ser um número a partir de 0.")
    public String page;

    @RestQuery
    @Pattern(regexp = "\\s*\\d{0,3}\\s*", message = "O tamanho da página deve estar entre 1 e 100.")
    public String size;
}
