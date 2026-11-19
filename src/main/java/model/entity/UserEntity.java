package model.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import model.entity.enums.UserRole;

import java.util.UUID;

@Entity
@Table(
        name = "tbuser",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_user_identifier", columnNames = "user_identifier")
        }
)
@Getter @Setter
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Setter(AccessLevel.NONE)
    @Column(nullable = false,updatable = false)
    private UUID userIdentifier;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String phone;

    private boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @PrePersist
    private void prePersist() {
        if (userIdentifier == null) {
            userIdentifier = UUID.randomUUID();
        }
    }
}