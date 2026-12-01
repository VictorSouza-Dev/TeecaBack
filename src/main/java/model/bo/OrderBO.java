package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.bo.validator.CouponValidator;
import model.dao.CartDAO;
import model.dao.CouponDAO;
import model.dao.OrderDAO;
import model.dao.ProductDAO;
import model.dto.request.order.RequestCreateOrderJson;
import model.dto.response.order.ResponseCheckoutItemJson;
import model.dto.response.order.ResponseCheckoutJson;
import model.dto.response.order.ResponseOrderJson;
import model.dto.response.order.ResponseOrderSummaryJson;
import model.entity.CartProductEntity;
import model.entity.CouponEntity;
import model.entity.OrderEntity;
import model.entity.OrderItemEntity;
import model.entity.ProductEntity;
import model.entity.UserEntity;
import model.entity.enums.OrderStatus;
import model.mapper.OrderMapper;
import model.security.token.JwtTokenParser;
import model.services.CheckoutCalculator;
import model.services.OrderCancellationService;
import shared.exceptions.ConflictException;
import shared.exceptions.ErrorOnValidationException;
import shared.exceptions.InvalidTokenException;
import shared.exceptions.NotFoundException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RequestScoped
public class OrderBO {

    private static final String CART_NOT_FOUND = "Carrinho não encontrado.";
    private static final String ORDER_NOT_FOUND = "Pedido não encontrado.";

    @Inject OrderDAO orderDAO;
    @Inject CartDAO cartDao;
    @Inject ProductDAO productDAO;
    @Inject CheckoutCalculator calculator;
    @Inject CouponDAO couponDAO;
    @Inject CouponValidator couponValidator;
    @Inject OrderCancellationService cancellation;
    @Inject OrderMapper orderMapper;
    @Inject JwtTokenParser token;

    @Transactional
    public ResponseCheckoutJson preview(UUID cartPublicId, String couponCode) {
        var user = getAuthenticatedUser();
        var cart = cartDao.findByPublicIdAndUserId(cartPublicId, user.getId())
                .orElseThrow(() -> new NotFoundException(CART_NOT_FOUND));

        var totals = calculator.calculate(cart.getProducts(), null);
        var issues = findIssues(cart.getProducts());

        var code = CouponEntity.normalizeCode(couponCode);
        CouponEntity coupon = null;
        String couponError = null;

        if (code != null) {
            var found = couponDAO.findByCode(code);
            couponError = couponValidator.findProblem(found, user.getId(), totals.subtotal()).orElse(null);

            if (couponError == null) {
                coupon = found.orElseThrow();
                totals = calculator.calculate(cart.getProducts(), coupon);
            }
        }

        var items = totals.lines().stream()
                .map(line -> new ResponseCheckoutItemJson(
                        line.product().getPublicId(),
                        line.product().getName(),
                        "/imageitem/" + line.product().getPublicId(),
                        line.unitPrice(),
                        line.quantity(),
                        line.product().getQuantity(),
                        line.subtotal()))
                .toList();

        return new ResponseCheckoutJson(
                cart.getPublicId(),
                cart.getName(),
                items,
                totals.totalItems(),
                totals.subtotal(),
                totals.shippingFee(),
                calculator.freeShippingFrom(),
                totals.discount(),
                totals.total(),
                issues.isEmpty(),
                issues,
                coupon != null ? coupon.getCode() : null,
                couponError
        );
    }

    @Transactional
    public ResponseOrderJson create(RequestCreateOrderJson request) {
        var user = getAuthenticatedUser();

        var cart = cartDao.findByPublicIdAndUserIdForUpdate(request.cartPublicId(), user.getId())
                .orElseThrow(() -> new NotFoundException(CART_NOT_FOUND));

        var lockedProducts = lockProducts(cartDao.findProductIds(cart.getId()));
        var cartItems = List.copyOf(cart.getProducts());

        if (cartItems.stream().anyMatch(item -> !lockedProducts.contains(item.getProduct().getId())))
            throw new ConflictException("O carrinho foi alterado durante a confirmação. Revise e tente novamente.");

        var issues = findIssues(cartItems);

        if (!issues.isEmpty())
            throw new ErrorOnValidationException(issues);

        var totals = calculator.calculate(cartItems, null);
        var coupon = lockCoupon(request.couponCode(), user.getId(), totals);

        if (coupon != null)
            totals = calculator.calculate(cartItems, coupon);

        if (totals.total().compareTo(request.expectedTotal()) != 0)
            throw new ConflictException(
                    "Os valores mudaram desde a sua revisão. Confira o novo total antes de confirmar.");

        var order = new OrderEntity();
        order.setUser(user);
        order.setStatus(OrderStatus.AGUARDANDO_PAGAMENTO);
        order.setSubtotal(totals.subtotal());
        order.setShippingFee(totals.shippingFee());
        order.setDiscount(totals.discount());
        order.setTotal(totals.total());

        if (coupon != null) {
            order.setCoupon(coupon);
            order.setCouponCode(coupon.getCode());
        }

        for (var line : totals.lines()) {
            var item = new OrderItemEntity();
            item.setProduct(line.product());
            item.setProductName(line.product().getName());
            item.setUnitPrice(line.unitPrice());
            item.setQuantity(line.quantity());
            item.setSubtotal(line.subtotal());
            order.addItem(item);

            line.product().setQuantity(line.product().getQuantity() - line.quantity());
        }

        cartItems.forEach(cart::removeItem);
        orderDAO.save(order);

        return toResponse(order);
    }

    @Transactional
    public List<ResponseOrderSummaryJson> getMyOrders() {
        return orderDAO.findByUserId(getAuthenticatedUser().getId())
                .stream()
                .map(orderMapper::toSummary)
                .toList();
    }

    @Transactional
    public ResponseOrderJson getByPublicId(UUID publicId) {
        return orderDAO.findByPublicIdAndUserId(publicId, getAuthenticatedUser().getId())
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException(ORDER_NOT_FOUND));
    }

    @Transactional
    public ResponseOrderJson cancel(UUID publicId) {
        var order = orderDAO.findByPublicIdAndUserIdForUpdate(publicId, getAuthenticatedUser().getId())
                .orElseThrow(() -> new NotFoundException(ORDER_NOT_FOUND));

        switch (order.getStatus()) {
            case CANCELADO -> throw new ConflictException("Este pedido já está cancelado.");
            case ESTORNADO -> throw new ConflictException("Este pedido já foi estornado.");
            case AGUARDANDO_PAGAMENTO -> cancellation.cancel(order);
            case PAGO -> {
                if (!cancellation.customerCanCancel(order))
                    throw new ConflictException(
                            "O prazo para cancelar este pedido terminou. Fale com a loja para pedir o estorno.");

                cancellation.refund(order, "Cancelado pelo cliente dentro do prazo.");
            }
        }

        return toResponse(order);
    }

    private ResponseOrderJson toResponse(OrderEntity order) {
        return orderMapper.toResponse(
                order,
                cancellation.customerCanCancel(order),
                cancellation.customerDeadline(order).orElse(null));
    }

    private CouponEntity lockCoupon(String couponCode, long userId, CheckoutCalculator.Totals totals) {
        var code = CouponEntity.normalizeCode(couponCode);

        if (code == null) return null;

        var coupon = couponDAO.findByCodeForUpdate(code);
        var problem = couponValidator.findProblem(coupon, userId, totals.subtotal());

        if (problem.isPresent())
            throw new ErrorOnValidationException(List.of(problem.get()));

        return coupon.orElseThrow();
    }

    private Set<Long> lockProducts(List<Long> productIds) {
        if (productIds.isEmpty()) return Set.of();

        return productDAO.findByIdsForUpdate(productIds)
                .stream()
                .map(ProductEntity::getId)
                .collect(Collectors.toSet());
    }

    private List<String> findIssues(Collection<CartProductEntity> items) {
        if (items.isEmpty()) return List.of("O carrinho está vazio.");

        var issues = new ArrayList<String>();

        for (var item : items) {
            var product = item.getProduct();

            if (item.getQuantity() > product.getQuantity()) {
                issues.add("Estoque insuficiente para \"" + product.getName() + "\": disponível "
                        + product.getQuantity() + ", no carrinho " + item.getQuantity() + ".");
            }
        }

        return issues;
    }

    private UserEntity getAuthenticatedUser() {
        var user = token.getUser();

        if (user == null)
            throw new InvalidTokenException();

        return user;
    }
}
