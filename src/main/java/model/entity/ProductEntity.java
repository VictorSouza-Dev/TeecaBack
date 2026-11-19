package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import model.entity.base.BaseEntity;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tbproduct")
@Getter @Setter
public class ProductEntity extends BaseEntity {

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(columnDefinition = "TEXT")
    private String longDescription;

    private double price;

    private int quantity;

    @Column(unique = true)
    private String sku;

    private String size;

    private String itemCondition;

    private String storageLocation;

    @Column(columnDefinition = "bytea")
    @Basic(fetch = FetchType.EAGER)
    private byte[] imageData;

    private String mimeType;

    @ManyToMany
    @JoinTable(
            name = "tbproduct_category",
            joinColumns = @JoinColumn(
                    name = "product_id",
                    foreignKey = @ForeignKey(name = "fk_product_category_product")
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "category_id",
                    foreignKey = @ForeignKey(name = "fk_product_category_category")
            )
    )
    private List<CategoryEntity> categories = new ArrayList<>();
}