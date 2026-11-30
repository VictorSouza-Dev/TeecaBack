package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.OrderDAO;
import model.dto.request.payment.RequestPaymentJson;
import model.dto.request.payment.RequestSimulatePaymentJson;
import model.dto.response.order.ResponseOrderJson;
import model.entity.OrderEntity;
import model.entity.PaymentEntity;
import model.entity.enums.OrderStatus;
import model.entity.enums.PaymentStatus;
import model.mapper.OrderMapper;
import model.security.token.parse.JwtTokenParser;
import model.services.OrderCancellationService;
import model.services.PaymentSimulator;
import shared.exceptions.exceptionsBase.ConflictException;
import shared.exceptions.exceptionsBase.InvalidTokenException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.time.Instant;
import java.util.UUID;

/**
 * Pagamento simulado dos pedidos do usuário autenticado. Cada operação trava o pedido, então
 * pagamento e situação do pedido mudam juntos e um pedido não é pago duas vezes.
 */
@RequestScoped
public class PaymentBO {

    @Inject OrderDAO orderDAO;
    @Inject PaymentSimulator simulator;
    @Inject OrderMapper orderMapper;
    @Inject OrderCancellationService cancellation;
    @Inject JwtTokenParser token;

    /** Cria uma cobrança no valor do pedido. Uma cobrança pendente anterior é substituída. */
    @Transactional
    public ResponseOrderJson pay(UUID orderPublicId, RequestPaymentJson request) {
        var order = getPayableOrder(orderPublicId);
        var status = simulator.initialStatus(request.method(), request.simulatedResult());

        // Grava o cancelamento antes de inserir: só pode existir uma cobrança ativa por pedido
        order.cancelPendingPayments();
        orderDAO.flush();

        var payment = new PaymentEntity();
        payment.setMethod(request.method());
        payment.setAmount(order.getTotal());
        payment.setTransactionReference(simulator.newTransactionReference());
        order.addPayment(payment);
        apply(order, payment, status);
        orderDAO.flush();

        return toResponse(order);
    }

    /** Simula a resposta da instituição financeira para uma cobrança pendente. */
    @Transactional
    public ResponseOrderJson simulate(UUID orderPublicId, UUID paymentPublicId,
                                      RequestSimulatePaymentJson request) {
        var order = getPayableOrder(orderPublicId);

        var payment = order.getPayments().stream()
                .filter(p -> p.getPublicId().equals(paymentPublicId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Pagamento não encontrado."));

        if (payment.getStatus() != PaymentStatus.PENDENTE)
            throw new ConflictException("Este pagamento não está mais pendente.");

        if (payment.getAmount().compareTo(order.getTotal()) != 0)
            throw new ConflictException("O valor do pagamento não corresponde ao valor do pedido.");

        apply(order, payment, simulator.finalStatus(request.result()));
        orderDAO.flush();

        return toResponse(order);
    }

    private ResponseOrderJson toResponse(OrderEntity order) {
        return orderMapper.toResponse(
                order,
                cancellation.customerCanCancel(order),
                cancellation.customerDeadline(order).orElse(null));
    }

    private void apply(OrderEntity order, PaymentEntity payment, PaymentStatus status) {
        payment.setStatus(status);

        if (status == PaymentStatus.APROVADO) {
            payment.setPaidAt(Instant.now());
            order.setStatus(OrderStatus.PAGO);
        }
    }

    private OrderEntity getPayableOrder(UUID publicId) {
        var user = token.getUser();

        if (user == null)
            throw new InvalidTokenException();

        var order = orderDAO.findByPublicIdAndUserIdForUpdate(publicId, user.getId())
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado."));

        switch (order.getStatus()) {
            case PAGO -> throw new ConflictException("Este pedido já foi pago.");
            case CANCELADO -> throw new ConflictException("Um pedido cancelado não pode ser pago.");
            case ESTORNADO -> throw new ConflictException("Um pedido estornado não pode ser pago.");
            case AGUARDANDO_PAGAMENTO -> { }
        }

        return order;
    }
}
