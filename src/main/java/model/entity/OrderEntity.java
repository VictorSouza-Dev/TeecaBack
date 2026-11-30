package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import model.entity.base.BaseEntity;
import model.entity.enums.OrderStatus;
import model.entity.enums.PaymentStatus;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Pedido. Os valores são calculados pelo backend na criação e não mudam depois. */
@Entity
@Table(
        name = "tborder",
        indexes = {
                @Index(name = "idx_order_user", columnList = "user_id, created_at"),
                @Index(name = "idx_order_coupon", columnList = "coupon_id")
        }
)
@Getter
public class OrderEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_order_user"))
    @Setter
    private UserEntity user;

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    @Setter
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    @Setter
    private BigDecimal shippingFee;

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    @Setter
    private BigDecimal discount;

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    @Setter
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Setter
    private OrderStatus status;

    /** Cupom usado na compra, se houver. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id", updatable = false,
            foreignKey = @ForeignKey(name = "fk_order_coupon"))
    @Setter
    private CouponEntity coupon;

    /** Código do cupom no momento da compra. */
    @Column(length = 30, updatable = false)
    @Setter
    private String couponCode;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    @BatchSize(size = 50)
    private List<OrderItemEntity> items = new ArrayList<>();

    /** Todas as tentativas de pagamento, da mais antiga para a mais recente. */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @OrderBy("id")
    @BatchSize(size = 50)
    private List<PaymentEntity> payments = new ArrayList<>();

    public void addItem(OrderItemEntity item) {
        items.add(item);
        item.setOrder(this);
    }

    public void addPayment(PaymentEntity payment) {
        payments.add(payment);
        payment.setOrder(this);
    }

    /** Invalida as cobranças que ainda aguardam confirmação. */
    public void cancelPendingPayments() {
        payments.stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.PENDENTE)
                .forEach(payment -> payment.setStatus(PaymentStatus.CANCELADO));
    }

    public Optional<PaymentEntity> latestPayment() {
        return payments.isEmpty() ? Optional.empty() : Optional.of(payments.get(payments.size() - 1));
    }

    /** Soma das quantidades de todos os itens. */
    public int totalItems() {
        return items.stream().mapToInt(OrderItemEntity::getQuantity).sum();
    }
}
