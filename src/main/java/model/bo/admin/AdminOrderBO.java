package model.bo.admin;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.OrderDAO;
import model.dto.request.order.RequestRefundOrderJson;
import model.dto.response.admin.ResponseAdminOrderDetailJson;
import model.dto.response.admin.ResponseAdminOrderSummaryJson;
import model.entity.enums.OrderStatus;
import model.mapper.AdminMapper;
import model.services.OrderCancellationService;
import shared.exceptions.exceptionsBase.ConflictException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.util.List;
import java.util.UUID;

/** Visão administrativa dos pedidos e pagamentos. A única alteração permitida é o estorno. */
@RequestScoped
public class AdminOrderBO {

    @Inject OrderDAO orderDAO;
    @Inject AdminMapper adminMapper;
    @Inject OrderCancellationService cancellation;

    @Transactional
    public List<ResponseAdminOrderSummaryJson> findAll() {
        return orderDAO.findAllWithUser()
                .stream()
                .map(adminMapper::toOrderSummary)
                .toList();
    }

    /** Estorna um pedido pago, sem limite de prazo, e devolve os itens ao estoque. */
    @Transactional
    public ResponseAdminOrderDetailJson refund(UUID publicId, RequestRefundOrderJson request) {
        var order = orderDAO.findByPublicIdForUpdate(publicId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado."));

        if (order.getStatus() != OrderStatus.PAGO)
            throw new ConflictException("Somente pedidos pagos podem ser estornados.");

        cancellation.refund(order, request.reason().trim());

        return adminMapper.toOrderDetail(order);
    }

    @Transactional
    public ResponseAdminOrderDetailJson findByPublicId(UUID publicId) {
        return orderDAO.findByPublicIdWithUser(publicId)
                .map(adminMapper::toOrderDetail)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado."));
    }
}
