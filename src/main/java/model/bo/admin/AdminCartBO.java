package model.bo.admin;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.CartDao;
import model.dto.response.admin.ResponseAdminCartDetailJson;
import model.dto.response.admin.ResponseAdminCartSummaryJson;
import model.mapper.AdminMapper;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.util.List;
import java.util.UUID;

/** Visão administrativa dos carrinhos: somente leitura. */
@RequestScoped
public class AdminCartBO {

    @Inject CartDao cartDao;
    @Inject AdminMapper adminMapper;

    @Transactional
    public List<ResponseAdminCartSummaryJson> findAll() {
        return cartDao.findAllWithDetails()
                .stream()
                .map(adminMapper::toCartSummary)
                .toList();
    }

    @Transactional
    public ResponseAdminCartDetailJson findByPublicId(UUID publicId) {
        return cartDao.findByPublicIdWithDetails(publicId)
                .map(adminMapper::toCartDetail)
                .orElseThrow(() -> new NotFoundException("Carrinho não encontrado."));
    }
}
