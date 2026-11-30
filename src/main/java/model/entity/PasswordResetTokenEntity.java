package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import model.entity.base.BaseEntity;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

/** Pedido de redefinição de senha. O token em si nunca é gravado, apenas o hash SHA-256. */
@Entity
@Table(
        name = "tbpassword_reset_token",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_password_reset_token_hash",
                columnNames = "token_hash"
        ),
        indexes = @Index(name = "idx_password_reset_token_user", columnList = "user_id")
)
@Getter @Setter
public class PasswordResetTokenEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_password_reset_token_user"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private UserEntity user;

    @Column(nullable = false, length = 64, updatable = false)
    private String tokenHash;

    @Column(nullable = false, updatable = false)
    private Instant expiresAt;

    /** Preenchido quando o token é usado ou substituído por um mais novo. */
    private Instant usedAt;
}
