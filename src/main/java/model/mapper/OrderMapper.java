package model.mapper;

import model.dto.response.order.ResponseOrderItemJson;
import model.dto.response.order.ResponseOrderJson;
import model.dto.response.order.ResponseOrderSummaryJson;
import model.dto.response.payment.ResponsePaymentJson;
import model.entity.OrderEntity;
import model.entity.OrderItemEntity;
import model.entity.PaymentEntity;
import model.services.PaymentSimulator;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;

@Mapper(componentModel = "jakarta-cdi", imports = {PaymentEntity.class, PaymentSimulator.class})
public interface OrderMapper {

    @Mapping(target = "publicId", source = "order.publicId")
    @Mapping(target = "createdAt", source = "order.createdAt")
    @Mapping(target = "status", source = "order.status")
    @Mapping(target = "totalItems", expression = "java(order.totalItems())")
    ResponseOrderJson toResponse(OrderEntity order, boolean cancellableByCustomer, Instant cancellationDeadline);

    @Mapping(target = "totalItems", expression = "java(order.totalItems())")
    @Mapping(target = "paymentMethod",
            expression = "java(order.latestPayment().map(PaymentEntity::getMethod).orElse(null))")
    @Mapping(target = "paymentStatus",
            expression = "java(order.latestPayment().map(PaymentEntity::getStatus).orElse(null))")
    @Mapping(target = "paidAt",
            expression = "java(order.latestPayment().map(PaymentEntity::getPaidAt).orElse(null))")
    ResponseOrderSummaryJson toSummary(OrderEntity order);

    @Mapping(target = "productPublicId", source = "product.publicId")
    @Mapping(target = "imageUrl", expression = "java(\"/imageitem/\" + item.getProduct().getPublicId())")
    ResponseOrderItemJson toItem(OrderItemEntity item);

    @Mapping(target = "orderPublicId", source = "order.publicId")
    @Mapping(target = "paymentCode", expression = "java(PaymentSimulator.paymentCode(payment))")
    ResponsePaymentJson toPayment(PaymentEntity payment);
}
