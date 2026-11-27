package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.bo.validator.ProductValidator;
import model.dao.CategoryDAO;
import model.dao.ProductDAO;
import model.dto.request.product.RequestProductJson;
import model.dto.response.product.ProductImageJson;
import model.dto.response.product.ResponseProductJson;
import model.dto.response.product.ResponseShortProductJson;
import model.entity.ProductEntity;
import model.mapper.ProductMapper;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;
import shared.exceptions.exceptionsBase.ImageProcessingException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.nio.file.Files;
import java.util.List;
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

    @Transactional
    public ResponseShortProductJson add(RequestProductJson request) {
        var errors = validator.validate(request, true);

        var category = categoryDAO.findByPublicId(request.categoryId).orElse(null);

        if(category == null)
            errors.add("Categoria não encontrada");

        if (!errors.isEmpty())
            throw new ErrorOnValidationException(errors);

        String fileName = imageProcessingBO.process(request.getImage());
        var product = productMapper.toProduct(request);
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
        validator.validateOrThrow(request, false);
        var product = getByPublicId(publicId);

        productMapper.update(request, product);

        if (request.getImage() != null) {
            product.setFileName(imageProcessingBO.process(request.getImage()));
            product.setMimeType("image/jpeg");
        }

        productDao.update(product);
        return productMapper.toResponse(product);
    }

    @Transactional
    public void delete(UUID publicId) {
        productDao.delete(getByPublicId(publicId));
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

    private ProductEntity getByPublicId(UUID publicId) {
        return productDao.findByPublicId(publicId).orElseThrow(() -> new NotFoundException("Item não encontrado."));
    }
}