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

/**
 * Cancelamento (pedido não pago) e estorno simulado (pedido pago), usados pelo cliente e pelo
 * painel. Nos dois casos os itens voltam ao estoque e o cupom volta a ficar disponível.
 *
 * <p>Os métodos que alteram o pedido exigem que ele já esteja travado na transação atual.</p>
 */
@ApplicationScoped
public class OrderCancellationService {

    @Inject OrderDAO orderDAO;
    @Inject ProductDAO productDAO;

    /** Dias após o pagamento em que o cliente pode cancelar sozinho; 0 deixa o estorno só com a loja. */
    @ConfigProperty(name = "teca.order.cancellation-window-days", defaultValue = "7")
    int windowDays;

    /** Até quando o cliente pode cancelar um pedido pago. Vazio para os demais pedidos. */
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

    /** Cancela um pedido que ainda não foi pago. */
    public void cancel(OrderEntity order) {
        returnToStock(order);
        order.cancelPendingPayments();
        order.setStatus(OrderStatus.CANCELADO);
        orderDAO.flush();
    }

    /** Estorna (de forma fictícia) o pagamento de um pedido pago. */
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
        // Os produtos são travados antes da leitura dos itens, para somar sobre o estoque atual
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
