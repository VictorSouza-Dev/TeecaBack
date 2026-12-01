package model.mapper;

import model.dto.request.category.RequestCreateCategoryJson;
import model.dto.response.category.ResponseCategoryJson;
import model.dto.response.category.ResponseCreateCategoryJson;
import model.entity.CategoryEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "jakarta-cdi")
public interface CategoryMapper {
    CategoryEntity toCategory(RequestCreateCategoryJson request);
    ResponseCreateCategoryJson toResponseCreate(CategoryEntity category);
    ResponseCategoryJson toResponse(CategoryEntity category);
}
