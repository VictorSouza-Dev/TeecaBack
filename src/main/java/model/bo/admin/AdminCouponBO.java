package model.bo.admin;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.CouponDAO;
import model.dto.request.coupon.RequestCouponJson;
import model.dto.response.admin.ResponseAdminCouponJson;
import model.entity.CouponEntity;
import model.entity.enums.CouponType;
import model.mapper.AdminMapper;
import shared.exceptions.exceptionsBase.ConflictException;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Cadastro de cupons. Alterar um cupom não muda pedidos já feitos. */
@RequestScoped
public class AdminCouponBO {

    private static final BigDecimal MAX_PERCENTAGE = BigDecimal.valueOf(100);

    @Inject CouponDAO couponDAO;
    @Inject AdminMapper adminMapper;

    @Transactional
    public List<ResponseAdminCouponJson> findAll() {
        return couponDAO.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public ResponseAdminCouponJson create(RequestCouponJson request) {
        var coupon = new CouponEntity();
        coupon.setActive(true);
        apply(coupon, request);
        couponDAO.save(coupon);

        return toResponse(coupon);
    }

    @Transactional
    public ResponseAdminCouponJson update(UUID publicId, RequestCouponJson request) {
        var coupon = getCoupon(publicId);
        apply(coupon, request);
        couponDAO.flush();

        return toResponse(coupon);
    }

    @Transactional
    public ResponseAdminCouponJson updateStatus(UUID publicId, boolean active) {
        var coupon = getCoupon(publicId);
        coupon.setActive(active);
        couponDAO.flush();

        return toResponse(coupon);
    }

    @Transactional
    public void delete(UUID publicId) {
        var coupon = getCoupon(publicId);

        if (couponDAO.countOrders(coupon.getId()) > 0)
            throw new ConflictException("Este cupom já foi usado em pedidos. Desative-o em vez de excluir.");

        couponDAO.delete(coupon);
    }

    private void apply(CouponEntity coupon, RequestCouponJson request) {
        var code = CouponEntity.normalizeCode(request.code());

        if (request.discountType() == CouponType.PERCENTUAL
                && request.discountValue().compareTo(MAX_PERCENTAGE) > 0)
            throw new ErrorOnValidationException(List.of("O desconto percentual não pode passar de 100%."));

        // Consulta antes de alterar a entidade, para o Hibernate não gravar o código repetido
        var sameCode = couponDAO.findByCode(code);

        if (sameCode.isPresent() && !Objects.equals(sameCode.get().getId(), coupon.getId()))
            throw new ErrorOnValidationException(List.of("Já existe um cupom com esse código."));

        coupon.setCode(code);
        coupon.setDiscountType(request.discountType());
        coupon.setDiscountValue(request.discountValue());
        coupon.setMinSubtotal(request.minSubtotal() != null ? request.minSubtotal() : BigDecimal.ZERO);
        coupon.setValidUntil(request.validUntil());
        coupon.setMaxUses(request.maxUses());
        coupon.setOncePerUser(request.oncePerUser() == null || request.oncePerUser());

        if (request.active() != null)
            coupon.setActive(request.active());
    }

    private ResponseAdminCouponJson toResponse(CouponEntity coupon) {
        return adminMapper.toCoupon(
                coupon, couponDAO.countUses(coupon.getId()), couponDAO.countOrders(coupon.getId()));
    }

    private CouponEntity getCoupon(UUID publicId) {
        return couponDAO.findByPublicIdForUpdate(publicId)
                .orElseThrow(() -> new NotFoundException("Cupom não encontrado."));
    }
}
