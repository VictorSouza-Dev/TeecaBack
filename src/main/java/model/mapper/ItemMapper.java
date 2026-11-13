package model.mapper;
import model.dto.response.item.ResponseShortItemJson;
import model.entity.ItemEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "jakarta-cdi")
public interface ItemMapper {
    ResponseShortItemJson toResponseShort(ItemEntity item);
}
