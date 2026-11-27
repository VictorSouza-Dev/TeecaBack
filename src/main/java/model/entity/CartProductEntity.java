package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import model.entity.base.BaseEntity;

@Entity
@Table(
        name = "tbcart_product",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_cart_item_product_product",
                columnNames = {"cart_id", "product_id"}
        )
)
@Getter @Setter
public class CartProductEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cart_product_cart"))
    private CartEntity cart;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cart_product_product"))
    private ProductEntity product;

    @Column(nullable = false)
    private Integer quantity;
}
