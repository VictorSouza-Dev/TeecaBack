package model.mapper;

import model.dto.request.cart.RequestCreateCartJson;
import model.dto.response.cart.ResponseCartJson;
import model.entity.CartEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "jakarta-cdi", uses = ProductMapper.class)
public interface CartMapper {
    ResponseCartJson toResponse(CartEntity cart);

    @Mapping(target = "products", ignore = true)
    CartEntity toCart(RequestCreateCartJson requestCreateCartJson);
}
