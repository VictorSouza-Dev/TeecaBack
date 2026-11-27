package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import model.entity.base.BaseEntity;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "tbcategory",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_name", columnNames = "name")
        }
)
@Getter @Setter
@NoArgsConstructor
public class CategoryEntity extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @ManyToMany(mappedBy = "categories")
    private List<ProductEntity> products = new ArrayList<>();

    public CategoryEntity(String name) {
        this.name = name;
    }
}