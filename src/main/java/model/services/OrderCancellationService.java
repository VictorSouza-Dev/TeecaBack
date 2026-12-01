package model.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import model.dao.OrderDAO;
import model.dao.ProductDAO;
import model.entity.OrderEntity;
import model.entity.PaymentEntity;
import model.entity.enums.OrderStatus;
import model.entity.enums.PaymentStatus;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@ApplicationScoped
public class OrderCancellationService {

    @Inject OrderDAO orderDAO;
    @Inject ProductDAO productDAO;

    @ConfigProperty(name = "teca.order.cancellation-window-days", defaultValue = "7")
    int windowDays;

    public Optional<Instant> customerDeadline(OrderEntity order) {
        if (order.getStatus() != OrderStatus.PAGO || windowDays <= 0) return Optional.empty();

        return approvedPayment(order).map(payment -> payment.getPaidAt().plus(Duration.ofDays(windowDays)));
    }

    public boolean customerCanCancel(OrderEntity order) {
        return order.getStatus() == OrderStatus.AGUARDANDO_PAGAMENTO
                || customerDeadline(order).map(deadline -> Instant.now().isBefore(deadline)).orElse(false);
    }

    public int windowDays() {
        return windowDays;
    }

    public void cancel(OrderEntity order) {
        returnToStock(order);
        order.cancelPendingPayments();
        order.setStatus(OrderStatus.CANCELADO);
        orderDAO.flush();
    }

    public void refund(OrderEntity order, String reason) {
        var payment = approvedPayment(order)
                .orElseThrow(() -> new IllegalStateException("Pedido pago sem pagamento aprovado: " + order.getId()));

        returnToStock(order);
        payment.setStatus(PaymentStatus.ESTORNADO);
        payment.setRefundedAt(Instant.now());
        payment.setRefundReason(reason);
        order.setStatus(OrderStatus.ESTORNADO);
        orderDAO.flush();
    }

    private void returnToStock(OrderEntity order) {
        productDAO.findByIdsForUpdate(orderDAO.findProductIds(order.getId()));

        for (var item : order.getItems()) {
            var product = item.getProduct();
            product.setQuantity(product.getQuantity() + item.getQuantity());
        }
    }

    private Optional<PaymentEntity> approvedPayment(OrderEntity order) {
        return order.getPayments().stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.APROVADO)
                .findFirst();
    }
}
