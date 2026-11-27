package model.bo.category;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.CategoryDAO;
import model.dto.request.category.RequestCreateCategoryJson;
import model.dto.response.category.ResponseCategoryJson;
import model.dto.response.category.ResponseCreateCategoryJson;
import model.entity.CategoryEntity;
import model.mapper.CategoryMapper;
import model.services.StringNormalizer;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CategoryBO {

    @Inject
    CategoryDAO categoryDAO;
    @Inject
    CategoryMapper categoryMapper;


    @Transactional
    public ResponseCreateCategoryJson add(RequestCreateCategoryJson request){
        var categoryName = request.name();

        if(categoryDAO.existsByName(StringNormalizer.normalize(categoryName))){
            throw  new ErrorOnValidationException(List.of("Já existe uma categoria com esse nome"));
        }

        var category = categoryMapper.toCategory(request);

        categoryDAO.save(category);

        return categoryMapper.toResponseCrete(category);
    }

    public List<ResponseCategoryJson> getAll(){
        var categories = categoryDAO.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();

        if(categories.isEmpty())
            throw  new NotFoundException("Nenhuma categoria encontrada.");

        return categories;
    }

    private CategoryEntity findByPublicId(UUID publicId) {
        return categoryDAO.findByPublicId(publicId)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
    }

}
