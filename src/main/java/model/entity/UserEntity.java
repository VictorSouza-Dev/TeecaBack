package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import model.entity.enums.UserRole;

import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String password;
    private String email;
    private UUID userIdentifier;
    private boolean active = true;
    private String phone;
    private UserRole role;

    @PrePersist
    public void prePersist() {
        if (userIdentifier == null) {
            userIdentifier = UUID.randomUUID();
        }
    }
}