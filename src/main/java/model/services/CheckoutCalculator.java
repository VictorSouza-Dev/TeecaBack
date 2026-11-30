package model.services;

import jakarta.enterprise.context.ApplicationScoped;
import model.entity.CartProductEntity;
import model.entity.CouponEntity;
import model.entity.ProductEntity;
import model.entity.enums.CouponType;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * Único ponto de cálculo dos valores de uma compra, usado na revisão e na criação do pedido.
 * Os preços vêm sempre dos produtos lidos do banco. As regras de frete e desconto são
 * configuradas em application.properties.
 */
@ApplicationScoped
public class CheckoutCalculator {

    private static final int SCALE = 2;
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @ConfigProperty(name = "teca.checkout.shipping.fee", defaultValue = "25.00")
    BigDecimal shippingFee;

    /** Subtotal a partir do qual o frete é grátis; 0 desativa o frete grátis. */
    @ConfigProperty(name = "teca.checkout.shipping.free-from", defaultValue = "250.00")
    BigDecimal freeShippingFrom;

    /** Percentual de desconto sobre o subtotal (0 a 100); 0 desativa o desconto. */
    @ConfigProperty(name = "teca.checkout.discount.percentage", defaultValue = "0")
    BigDecimal discountPercentage;

    /** Subtotal mínimo para o desconto ser aplicado. */
    @ConfigProperty(name = "teca.checkout.discount.min-subtotal", defaultValue = "0")
    BigDecimal discountMinSubtotal;

    public record Line(ProductEntity product, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
    }

    public record Totals(
            List<Line> lines,
            int totalItems,
            BigDecimal subtotal,
            BigDecimal shippingFee,
            BigDecimal discount,
            BigDecimal total
    ) {
    }

    /** @param coupon cupom já validado para esta compra, ou null. */
    public Totals calculate(Collection<CartProductEntity> items, CouponEntity coupon) {
        var lines = items.stream()
                .map(this::toLine)
                .sorted(Comparator.comparing((Line line) -> line.product().getName()))
                .toList();

        var subtotal = lines.stream().map(Line::subtotal).reduce(ZERO, BigDecimal::add);
        var shipping = shippingFor(subtotal, lines.isEmpty());
        // Desconto automático e cupom se somam, sem ultrapassar o valor dos produtos
        var discount = discountFor(subtotal).add(couponDiscount(coupon, subtotal)).min(subtotal);

        return new Totals(
                lines,
                lines.stream().mapToInt(Line::quantity).sum(),
                subtotal,
                shipping,
                discount,
                subtotal.add(shipping).subtract(discount)
        );
    }

    /** Null quando o frete grátis está desativado. */
    public BigDecimal freeShippingFrom() {
        return freeShippingFrom.signum() > 0 ? money(freeShippingFrom) : null;
    }

    private Line toLine(CartProductEntity item) {
        // O preço do produto é double no cadastro; valueOf usa a representação decimal exata exibida
        var unitPrice = money(BigDecimal.valueOf(item.getProduct().getPrice()));

        return new Line(
                item.getProduct(),
                item.getQuantity(),
                unitPrice,
                unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()))
        );
    }

    private BigDecimal shippingFor(BigDecimal subtotal, boolean empty) {
        var free = freeShippingFrom.signum() > 0 && subtotal.compareTo(freeShippingFrom) >= 0;

        return empty || free ? ZERO : money(shippingFee.max(BigDecimal.ZERO));
    }

    private BigDecimal discountFor(BigDecimal subtotal) {
        if (subtotal.compareTo(discountMinSubtotal) < 0) return ZERO;

        var percentage = discountPercentage.max(BigDecimal.ZERO).min(HUNDRED);

        return subtotal.multiply(percentage).divide(HUNDRED, SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal couponDiscount(CouponEntity coupon, BigDecimal subtotal) {
        if (coupon == null) return ZERO;

        var value = coupon.getDiscountType() == CouponType.PERCENTUAL
                ? subtotal.multiply(coupon.getDiscountValue()).divide(HUNDRED, SCALE, RoundingMode.HALF_UP)
                : money(coupon.getDiscountValue());

        return value.min(subtotal);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(SCALE, RoundingMode.HALF_UP);
    }
}
