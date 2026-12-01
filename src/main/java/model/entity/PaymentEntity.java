package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import model.entity.base.BaseEntity;
import model.entity.enums.PaymentMethod;
import model.entity.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "tbpayment",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_payment_transaction_reference",
                columnNames = "transaction_reference"
        ),
        indexes = @Index(name = "idx_payment_order", columnList = "order_id")
)
@Getter @Setter
public class PaymentEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_payment_order"))
    private OrderEntity order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, updatable = false)
    private PaymentMethod method;

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentStatus status;

    private Instant paidAt;

    private Instant refundedAt;

    private String refundReason;

    @Column(nullable = false, length = 40, updatable = false)
    private String transactionReference;
}
