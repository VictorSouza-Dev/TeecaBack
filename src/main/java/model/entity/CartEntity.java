package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import model.entity.base.BaseEntity;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tbcart")
@Getter
public class CartEntity extends BaseEntity {

    @Column(nullable = false)
    @Setter
    private String name;

    @Setter
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @Setter
    private UserEntity user;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartProductEntity> products = new ArrayList<>();

    public void addProduct(CartProductEntity product) {
        if(product == null){
            throw new ErrorOnValidationException(List.of("O item nao pode ser nulo"));
        }
        products.add(product);
        product.setCart(this);
    }

    public void removeItem(CartProductEntity product) {
        if (product != null && products.remove(product)) {
            product.setCart(null);
        }
    }

    public CartProductEntity findProduct(UUID productPublicId) {
        return products.stream()
                .filter(p -> p.getProduct().getPublicId().equals(productPublicId))
                .findFirst()
                .orElse(null);
    }
}