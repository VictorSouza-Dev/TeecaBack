package model.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

/**
 * Registro de uma requisição HTTP. É imutável e guarda apenas metadados.
 * <p>
 * Não estende BaseEntity: aqui {@code publicId} é o identificador público do <b>usuário</b>
 * que fez a requisição (nulo em acessos anônimos), e {@code createdAt}/{@code updatedAt}
 * não fazem sentido em um registro que nunca muda.
 */
@Entity
@Immutable
@Table(name = "tbaudit_log")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@lombok.AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AuditLogEntity {

    public static final int HTTP_METHOD_LENGTH = 16;
    public static final int ENDPOINT_LENGTH = 2048;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_public_id")
    private UUID publicId;

    @Column(nullable = false, length = HTTP_METHOD_LENGTH)
    private String httpMethod;

    /** Nulo quando a requisição não chegou a um método de controller. */
    private String controller;

    private String methodName;

    @Column(nullable = false, length = ENDPOINT_LENGTH)
    private String endpoint;

    @Column(nullable = false)
    private int statusCode;

    @Column(nullable = false)
    private Instant accessedAt;
}
