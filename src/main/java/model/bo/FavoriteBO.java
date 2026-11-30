package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.FavoriteDAO;
import model.dao.ProductDAO;
import model.dto.response.product.ResponseProductJson;
import model.entity.FavoriteEntity;
import model.entity.UserEntity;
import model.mapper.ProductMapper;
import model.security.token.parse.JwtTokenParser;
import shared.exceptions.exceptionsBase.InvalidTokenException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.util.List;
import java.util.UUID;

@RequestScoped
public class FavoriteBO {

    @Inject FavoriteDAO favoriteDAO;
    @Inject ProductDAO productDAO;
    @Inject ProductMapper productMapper;
    @Inject JwtTokenParser token;

    public List<ResponseProductJson> getMyFavorites() {
        var user = getUser();

        return favoriteDAO.findByUserId(user.getId())
                .stream()
                .map(FavoriteEntity::getProduct)
                .map(productMapper::toResponse)
                .toList();
    }

    public List<UUID> getMyFavoriteIds() {
        return favoriteDAO.findProductPublicIdsByUserId(getUser().getId());
    }

    /**
     * Idempotente: favoritar um produto que já é favorito não gera duplicidade.
     */
    @Transactional
    public void add(UUID productPublicId) {
        var user = getUser();

        if (favoriteDAO.findByUserAndProduct(user.getId(), productPublicId).isPresent())
            return;

        var product = productDAO.findByPublicId(productPublicId)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado."));

        var favorite = new FavoriteEntity();
        favorite.setUser(user);
        favorite.setProduct(product);

        favoriteDAO.save(favorite);
    }

    /**
     * Idempotente: remover um produto que não está nos favoritos não gera erro.
     */
    @Transactional
    public void remove(UUID productPublicId) {
        var user = getUser();

        favoriteDAO.findByUserAndProduct(user.getId(), productPublicId)
                .ifPresent(favoriteDAO::delete);
    }

    private UserEntity getUser() {
        var user = token.getUser();

        if (user == null)
            throw new InvalidTokenException();

        return user;
    }
}
