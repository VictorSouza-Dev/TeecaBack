package model.mapper;
import model.dto.response.item.ResponseShortProductJson;
import model.entity.ProductEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "jakarta-cdi")
public interface ProductMapper {
    ResponseShortProductJson toResponseShort(ProductEntity item);
}
