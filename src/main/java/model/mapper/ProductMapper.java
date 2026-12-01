package model.mapper;
import model.dto.request.product.RequestProductJson;
import model.dto.response.product.ResponseProductJson;
import model.dto.response.product.ResponseShortProductJson;
import model.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "jakarta-cdi", uses = CategoryMapper.class)
public interface ProductMapper {
    ResponseShortProductJson toResponseShort(ProductEntity product);

    @Mapping(target = "categories", ignore = true)
    ProductEntity toProduct(RequestProductJson product);

    @Mapping(target = "imageUrl", expression = "java(\"/imageitem/\" + product.getPublicId())")
    ResponseProductJson toResponse(ProductEntity product);

    @Mapping(target = "categories", ignore = true)
    void update(
            RequestProductJson request,
            @MappingTarget ProductEntity product
    );
}
