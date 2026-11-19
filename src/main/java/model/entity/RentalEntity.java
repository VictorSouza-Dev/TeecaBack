package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import model.entity.base.BaseEntity;
import model.entity.enums.Status;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tbrental")
@Getter @Setter
public class RentalEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_rental_user")
    )
    private UserEntity user;

    private String projectName;

    private LocalDate startDate;

    private LocalDate endDate;

    private String description;

    @Enumerated(EnumType.STRING)
    private Status status;

    @OneToMany(
            mappedBy = "rental",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<RentalProductEntity> products = new ArrayList<>();
}