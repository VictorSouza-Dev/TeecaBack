package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.CartDao;
import model.dao.ProductDAO;
import model.dto.request.cart.RequestAddProductCartJson;
import model.dto.request.cart.RequestCreateCartJson;
import model.dto.request.cartProduct.RequestCartProductJson;
import model.dto.response.cart.ResponseCartJson;
import model.entity.CartProductEntity;
import model.entity.ProductEntity;
import model.mapper.CartMapper;
import model.security.token.parse.JwtTokenParser;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequestScoped
public class CartBO {

    @Inject CartDao cartDao;
    @Inject JwtTokenParser token;
    @Inject CartMapper cartMapper;
    @Inject ProductDAO productDAO;
    @Inject

    public List<ResponseCartJson> getMyCarts() {
        var user = token.getUser();

        return cartDao.getByUserId(user.getId())
                .stream()
                .map(cartMapper::toResponse)
                .toList();
    }

    @Transactional
    public void create(RequestCreateCartJson request) {
        var errors = new ArrayList<String>();

        var user = token.getUser();

        var productsPublicId = request.products()
                .stream()
                .map(RequestCartProductJson::productPublicId)
                .toList();

        var products = productDAO.findByPublicIds(productsPublicId);

        Map<UUID, ProductEntity> productsByPublicId = products.stream()
                .collect(Collectors.toMap(
                        ProductEntity::getPublicId,
                        Function.identity()
                ));

        var cart = cartMapper.toCart(request);
        cart.setUser(user);

        for (var productRequest : request.products()) {

            var product = productsByPublicId.get(productRequest.productPublicId());

           if(product == null){
               errors.add("Produto com o id: " + productRequest.productPublicId() + " não encontrado.");
               continue;
           }

            var cartProduct = new CartProductEntity();
            cartProduct.setProduct(product);
            cartProduct.setQuantity(productRequest.quantity());

            cart.addProduct(cartProduct);
        }

        cartDao.save(cart);
    }

    @Transactional
    public void addProduct(RequestAddProductCartJson request, UUID userPublicId) {
        var cart = cartDao.findByPublicId(request.cartPublicId())
                .orElseThrow(() -> new NotFoundException("Carrinho não encontrado"));

        if (!cart.getUser().getPublicId().equals(userPublicId))
            throw new ErrorOnValidationException(List.of("Carrinho não pertence ao usuário"));

        var product = productDAO.findByPublicId(request.productPublicId())
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));

        var existing = cart.findProduct(product.getPublicId());
        int desired = request.quantity() + (existing != null ? existing.getQuantity() : 0);

        if (desired > product.getQuantity())
            throw new ErrorOnValidationException(
                    List.of("Quantidade em estoque menor do que a quantidade requerida"));

        if (existing != null) {
            existing.setQuantity(desired);
        } else {
            var cartProduct = new CartProductEntity();
            cartProduct.setProduct(product);
            cartProduct.setQuantity(request.quantity());
            cart.addProduct(cartProduct);
        }
    }
}
