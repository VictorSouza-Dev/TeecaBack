package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import model.entity.base.BaseEntity;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(
        name = "tbfavorite",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_favorite_user_product",
                columnNames = {"user_id", "product_id"}
        )
)
@Getter @Setter
public class FavoriteEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_favorite_user"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private UserEntity user;

    // Ao excluir um produto, os favoritos dele são removidos pelo próprio banco
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_favorite_product"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private ProductEntity product;
}
