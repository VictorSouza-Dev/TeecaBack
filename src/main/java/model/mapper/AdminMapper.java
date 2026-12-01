package model.mapper;

import model.dto.response.admin.ResponseAdminCartDetailJson;
import model.dto.response.admin.ResponseAdminCartItemJson;
import model.dto.response.admin.ResponseAdminCartOwnerJson;
import model.dto.response.admin.ResponseAdminCartSummaryJson;
import model.dto.response.admin.ResponseAdminCouponJson;
import model.dto.response.admin.ResponseAdminOrderDetailJson;
import model.dto.response.admin.ResponseAdminOrderSummaryJson;
import model.dto.response.admin.ResponseAdminProductSummaryJson;
import model.dto.response.admin.ResponseAdminUserDetailJson;
import model.dto.response.admin.ResponseAdminUserJson;
import model.dto.response.admin.ResponseAuditLogJson;
import model.entity.AuditLogEntity;
import model.entity.CartEntity;
import model.entity.CartProductEntity;
import model.entity.CouponEntity;
import model.entity.OrderEntity;
import model.entity.PaymentEntity;
import model.entity.ProductEntity;
import model.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Comparator;
import java.util.List;

@Mapper(componentModel = "jakarta-cdi", uses = OrderMapper.class, imports = PaymentEntity.class)
public interface    AdminMapper {

    @Mapping(target = "owner", source = "user")
    @Mapping(target = "totalItems", expression = "java(order.totalItems())")
    @Mapping(target = "paymentMethod",
            expression = "java(order.latestPayment().map(PaymentEntity::getMethod).orElse(null))")
    @Mapping(target = "paymentStatus",
            expression = "java(order.latestPayment().map(PaymentEntity::getStatus).orElse(null))")
    @Mapping(target = "paidAt",
            expression = "java(order.latestPayment().map(PaymentEntity::getPaidAt).orElse(null))")
    ResponseAdminOrderSummaryJson toOrderSummary(OrderEntity order);

    @Mapping(target = "owner", source = "user")
    @Mapping(target = "totalItems", expression = "java(order.totalItems())")
    ResponseAdminOrderDetailJson toOrderDetail(OrderEntity order);

    @Mapping(target = "publicId", source = "coupon.publicId")
    @Mapping(target = "createdAt", source = "coupon.createdAt")
    @Mapping(target = "expired", expression = "java(coupon.isExpired())")
    ResponseAdminCouponJson toCoupon(CouponEntity coupon, long uses, long orderCount);

    ResponseAdminProductSummaryJson toProductSummary(ProductEntity product);

    ResponseAuditLogJson toAuditLog(AuditLogEntity log);

    ResponseAdminCartOwnerJson toOwner(UserEntity user);

    @Mapping(target = "publicId", source = "user.publicId")
    @Mapping(target = "name", source = "user.name")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "role", source = "user.role")
    @Mapping(target = "active", source = "user.active")
    @Mapping(target = "createdAt", source = "user.createdAt")
    @Mapping(target = "cartCount", source = "cartCount")
    ResponseAdminUserJson toUser(UserEntity user, long cartCount);

    @Mapping(target = "publicId", source = "user.publicId")
    @Mapping(target = "name", source = "user.name")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "role", source = "user.role")
    @Mapping(target = "active", source = "user.active")
    @Mapping(target = "createdAt", source = "user.createdAt")
    @Mapping(target = "updatedAt", source = "user.updatedAt")
    @Mapping(target = "favoriteCount", source = "favoriteCount")
    @Mapping(target = "carts", source = "carts")
    ResponseAdminUserDetailJson toUserDetail(UserEntity user, long favoriteCount, List<CartEntity> carts);

    @Mapping(target = "owner", source = "user")
    @Mapping(target = "totalItems", expression = "java(totalItems(cart))")
    @Mapping(target = "totalPrice", expression = "java(totalPrice(cart))")
    ResponseAdminCartSummaryJson toCartSummary(CartEntity cart);

    @Mapping(target = "owner", source = "user")
    @Mapping(target = "items", expression = "java(toItems(cart))")
    @Mapping(target = "totalItems", expression = "java(totalItems(cart))")
    @Mapping(target = "totalPrice", expression = "java(totalPrice(cart))")
    ResponseAdminCartDetailJson toCartDetail(CartEntity cart);

    @Mapping(target = "productPublicId", source = "product.publicId")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "imageUrl", expression = "java(\"/imageitem/\" + item.getProduct().getPublicId())")
    @Mapping(target = "unitPrice", source = "product.price")
    @Mapping(target = "stock", source = "product.quantity")
    @Mapping(target = "quantity", source = "quantity")
    @Mapping(target = "subtotal", expression = "java(item.getProduct().getPrice() * item.getQuantity())")
    ResponseAdminCartItemJson toCartItem(CartProductEntity item);

    default List<ResponseAdminCartItemJson> toItems(CartEntity cart) {
        return cart.getProducts().stream()
                .sorted(Comparator.comparing((CartProductEntity item) -> item.getProduct().getName()))
                .map(this::toCartItem)
                .toList();
    }

    default int totalItems(CartEntity cart) {
        return cart.getProducts().stream().mapToInt(CartProductEntity::getQuantity).sum();
    }

    default double totalPrice(CartEntity cart) {
        return cart.getProducts().stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();
    }
}
