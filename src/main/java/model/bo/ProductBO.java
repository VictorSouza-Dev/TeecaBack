package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.bo.validator.ProductValidator;
import model.dao.CartDao;
import model.dao.CategoryDAO;
import model.dao.OrderDAO;
import model.dao.ProductDAO;
import model.dao.RentalDAO;
import model.dto.request.product.RequestProductJson;
import model.dto.response.product.ProductImageJson;
import model.dto.response.product.ResponseProductJson;
import model.dto.response.product.ResponseShortProductJson;
import model.entity.CategoryEntity;
import model.entity.ProductEntity;
import model.mapper.ProductMapper;
import shared.exceptions.exceptionsBase.ConflictException;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;
import shared.exceptions.exceptionsBase.ImageProcessingException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RequestScoped
public class ProductBO {

    @Inject
    ProductDAO productDao;
    @Inject ImageProcessingService imageProcessingBO;
    @Inject ProductMapper productMapper;
    @Inject ProductValidator validator;
    @Inject
    CategoryDAO categoryDAO;
    @Inject CartDao cartDao;
    @Inject RentalDAO rentalDAO;
    @Inject OrderDAO orderDAO;

    @Transactional
    public ResponseShortProductJson add(RequestProductJson request) {
        validator.normalize(request);
        var errors = validator.validate(request, true);

        var categories = findRequestedCategories(request, errors);

        if (categories.isEmpty() && requestedCategoryIds(request).isEmpty())
            errors.add("Selecione ao menos uma categoria");

        if (request.getSku() != null && productDao.existsBySku(request.getSku()))
            errors.add("Já existe um produto com esse SKU");

        if (!errors.isEmpty())
            throw new ErrorOnValidationException(errors);

        String fileName = imageProcessingBO.process(request.getImage());
        var product = productMapper.toProduct(request);
        product.getCategories().addAll(categories);
        product.setFileName(fileName);
        product.setMimeType("image/jpeg");

        productDao.save(product);
        return productMapper.toResponseShort(product);
    }

    public List<ResponseProductJson> findAll() {
        return productDao.findAll().stream().map(productMapper::toResponse).toList();
    }

    public ResponseProductJson findByPublicId(UUID publicId) {
        return productMapper.toResponse(getByPublicId(publicId));
    }

    @Transactional
    public ResponseProductJson update(UUID publicId, RequestProductJson request) {
        var product = getByPublicId(publicId);

        validator.normalize(request);
        var errors = validator.validate(request, false);
        var categories = findRequestedCategories(request, errors);

        if (request.getSku() != null && productDao.existsBySkuAndPublicIdNot(request.getSku(), publicId))
            errors.add("Já existe um produto com esse SKU");

        if (!errors.isEmpty())
            throw new ErrorOnValidationException(errors);

        productMapper.update(request, product);

        // Troca as categorias apenas quando novas forem informadas
        if (!categories.isEmpty()) {
            product.getCategories().clear();
            product.getCategories().addAll(categories);
        }

        if (request.getImage() != null) {
            product.setFileName(imageProcessingBO.process(request.getImage()));
            product.setMimeType("image/jpeg");
        }

        productDao.update(product);
        return productMapper.toResponse(product);
    }

    @Transactional
    public void delete(UUID publicId) {
        var product = getByPublicId(publicId);

        // Carrinhos, pedidos e locações referenciam o produto: excluí-lo alteraria dados de usuários
        var cartCount = cartDao.countByProductId(product.getId());
        if (cartCount > 0) {
            throw new ConflictException("Não é possível excluir o produto: ele está em " + cartCount
                    + " carrinho(s). Se não estiver mais disponível, altere o estoque para 0.");
        }

        if (orderDAO.countByProductId(product.getId()) > 0) {
            throw new ConflictException("Não é possível excluir o produto: ele faz parte de pedidos registrados. "
                    + "Se não estiver mais disponível, altere o estoque para 0.");
        }

        if (rentalDAO.countByProductId(product.getId()) > 0) {
            throw new ConflictException("Não é possível excluir o produto: ele faz parte de locações registradas.");
        }

        productDao.delete(product);
    }

    public ProductImageJson getImage(UUID publicId) {
        var product = productDao.findByPublicId(publicId).orElse(null);

        if (product == null) throw new NotFoundException("Produto não encontrado.");

        if (product.getFileName() == null) throw new NotFoundException("O produto não possui imagem.");

        var path = imageProcessingBO.resolve(product.getFileName());
        if (!Files.isRegularFile(path)) {
            throw new ImageProcessingException("Arquivo do produto " + publicId + " não encontrado em disco.", null);
        }
        return new ProductImageJson(path.toFile(), product.getMimeType());
    }

    private List<UUID> requestedCategoryIds(RequestProductJson request) {
        var ids = new ArrayList<UUID>();

        if (request.getCategoryIds() != null)
            ids.addAll(request.getCategoryIds());

        if (request.getCategoryId() != null)
            ids.add(request.getCategoryId());

        return ids.stream().filter(Objects::nonNull).distinct().toList();
    }

    private List<CategoryEntity> findRequestedCategories(RequestProductJson request, List<String> errors) {
        var categories = new ArrayList<CategoryEntity>();

        for (var id : requestedCategoryIds(request)) {
            categoryDAO.findByPublicId(id)
                    .ifPresentOrElse(categories::add, () -> errors.add("Categoria não encontrada"));
        }

        return categories;
    }

    private ProductEntity getByPublicId(UUID publicId) {
        return productDao.findByPublicId(publicId).orElseThrow(() -> new NotFoundException("Item não encontrado."));
    }
}