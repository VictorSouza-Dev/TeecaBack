package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import model.entity.base.BaseEntity;

import java.math.BigDecimal;

/**
 * Item de um pedido. Nome e preço unitário são copiados do produto no momento da compra,
 * para que o histórico não mude quando o produto for alterado.
 */
@Entity
@Table(
        name = "tborder_item",
        indexes = {
                @Index(name = "idx_order_item_order", columnList = "order_id"),
                @Index(name = "idx_order_item_product", columnList = "product_id")
        }
)
@Getter @Setter
public class OrderItemEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_order_item_order"))
    private OrderEntity order;

    /** Referência ao produto atual, usada para a imagem, o link e a devolução ao estoque. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_order_item_product"))
    private ProductEntity product;

    @Column(nullable = false, updatable = false)
    private String productName;

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal unitPrice;

    @Column(nullable = false, updatable = false)
    private int quantity;

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal subtotal;
}
