package model.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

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
    public static final int CLIENT_IP_LENGTH = 45;
    public static final int QUERY_STRING_LENGTH = 2048;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_public_id")
    private UUID publicId;

    @Column(nullable = false, length = HTTP_METHOD_LENGTH)
    private String httpMethod;

    private String controller;

    private String methodName;

    @Column(nullable = false, length = ENDPOINT_LENGTH)
    private String endpoint;

    @Column(nullable = false)
    private int statusCode;

    @Column(nullable = false)
    private Instant accessedAt;

    @Column(length = CLIENT_IP_LENGTH)
    private String clientIp;

    @Column(length = QUERY_STRING_LENGTH)
    private String queryString;

    @Column(columnDefinition = "TEXT")
    private String requestHeaders;

    @Column(columnDefinition = "TEXT")
    private String requestPayload;
}
