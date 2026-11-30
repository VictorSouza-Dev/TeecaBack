package model.bo.category;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.CategoryDAO;
import model.dao.ProductDAO;
import model.dto.request.category.RequestCreateCategoryJson;
import model.dto.request.category.RequestUpdateCategoryJson;
import model.dto.response.admin.ResponseAdminCategoryJson;
import model.dto.response.admin.ResponseCategoryCountJson;
import model.dto.response.category.ResponseCategoryJson;
import model.dto.response.category.ResponseCreateCategoryJson;
import model.entity.CategoryEntity;
import model.mapper.CategoryMapper;
import model.mapper.ProductMapper;
import model.services.StringNormalizer;
import shared.exceptions.exceptionsBase.ConflictException;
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
    @Inject
    ProductDAO productDAO;
    @Inject
    ProductMapper productMapper;


    @Transactional
    public ResponseCreateCategoryJson add(RequestCreateCategoryJson request){
        validateUniqueName(request.name(), null);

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

    @Transactional
    public ResponseCategoryJson update(UUID publicId, RequestUpdateCategoryJson request) {
        var category = findByPublicId(publicId);

        validateUniqueName(request.name(), publicId);
        category.setName(request.name().trim());

        return categoryMapper.toResponse(category);
    }

    /** Categorias com produtos associados não podem ser excluídas. */
    @Transactional
    public void delete(UUID publicId) {
        var category = findByPublicId(publicId);
        var productCount = categoryDAO.countProducts(category.getId());

        if (productCount > 0) {
            throw new ConflictException("Não é possível excluir a categoria \"" + category.getName()
                    + "\": há " + productCount + " produto(s) associado(s). "
                    + "Mova esses produtos para outra categoria antes de excluí-la.");
        }

        categoryDAO.delete(category);
    }

    public List<ResponseCategoryCountJson> getAllWithProductCount() {
        return categoryDAO.findAllWithProductCount();
    }

    @Transactional
    public ResponseAdminCategoryJson getWithProducts(UUID publicId) {
        var category = findByPublicId(publicId);
        var products = productDAO.findByCategoryId(category.getId())
                .stream()
                .map(productMapper::toResponse)
                .toList();

        return new ResponseAdminCategoryJson(
                category.getPublicId(), category.getName(), category.getCreatedAt(), products);
    }

    /** Compara os nomes ignorando maiúsculas e acentos. */
    private void validateUniqueName(String name, UUID ignoredPublicId) {
        var normalized = StringNormalizer.normalize(name.trim());

        var exists = categoryDAO.findAll()
                .stream()
                .filter(category -> !category.getPublicId().equals(ignoredPublicId))
                .anyMatch(category -> StringNormalizer.normalize(category.getName()).equals(normalized));

        if (exists) {
            throw new ErrorOnValidationException(List.of("Já existe uma categoria com esse nome"));
        }
    }

    private CategoryEntity findByPublicId(UUID publicId) {
        return categoryDAO.findByPublicId(publicId)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
    }

}
