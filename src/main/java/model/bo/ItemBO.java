package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.ProductDao;
import model.dto.request.item.RequestItemJson;
import model.dto.response.item.ResponseItemJson;
import model.entity.ProductEntity;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;
import shared.exceptions.exceptionsBase.NotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequestScoped
public class ItemBO {

    @Inject
    ProductDao productDao;

    @Transactional
    public ResponseItemJson add(RequestItemJson request){
        validate(request);
        ProductEntity product = new ProductEntity();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
       //product.setca(request.getCategory());
        product.setLongDescription(request.getLongDescription());
        product.setSku(request.getSku());
        product.setSize(request.getSize());
        product.setItemCondition(request.getItemCondition());
        product.setStorageLocation(request.getStorageLocation());

        if (request.getImage() != null) {
            product.setImageData(getImageData(request.getImage()));
            product.setMimeType(request.getImage().contentType());
        }

        productDao.save(product);

        return mapToResponse(product);
    }

    @Transactional
    public List<ResponseItemJson> listAll() {
        var ressult =  productDao.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return  ressult;
    }

    @Transactional
    public ProductEntity getImage(UUID id){
        var result = productDao.getByUUID(id);

        if (result == null){
            throw new NotFoundException("Item not found");
        }

        return result;
    }

    public ResponseItemJson findByUUID(UUID id) {
        var result = productDao.getByUUID(id);
        if (result == null) {
            throw new NotFoundException("Item não encontrado.");
        }
        return mapToResponse(result);
    }

    public ResponseItemJson findById(Long id) {
        ProductEntity item = productDao.findById(id);
        if (item == null) {
            throw new NotFoundException("Item não encontrado.");
        }
        return mapToResponse(item);
    }

    @Transactional
    public ResponseItemJson update(Long id, RequestItemJson request) {
        validate(request);

        ProductEntity product = productDao.findById(id);
        if (product == null) {
            throw new NotFoundException("Item não encontrado para atualização.");
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        //product.setCategory(request.getCategory());
        product.setLongDescription(request.getLongDescription());
        product.setSku(request.getSku());
        product.setSize(request.getSize());
        product.setItemCondition(request.getItemCondition());
        product.setStorageLocation(request.getStorageLocation());

        if (request.getImage() != null) {
            product.setImageData(getImageData(request.getImage()));
            product.setMimeType(request.getImage().contentType());
        }

        productDao.update(product);

        return mapToResponse(product);
    }

    @Transactional
    public void delete(UUID publicId) {
        ProductEntity item = productDao.getByUUID(publicId);
        if (item == null) {
            throw new NotFoundException("Item não encontrado para exclusão.");
        }
        productDao.delete(item);
    }

    private byte[] getImageData(FileUpload image){
        if (image == null) return null;
        try{
            return Files.readAllBytes(image.uploadedFile());
        }catch (IOException e){
            throw new ErrorOnValidationException(List.of("Imagem Inválida"));
        }
    }

    private void validate(RequestItemJson request){
        var errors = new ArrayList<String>();

        if (request.getPrice() == null || request.getPrice() <= 0){
            errors.add("O preço do item deve ser maior do que zero");
        }

        if (request.getQuantity() == null || request.getQuantity() <= 0){
            errors.add("A quantidade em estoque deve ser maior do que zero");
        }

        if (!errors.isEmpty()) {
            throw new ErrorOnValidationException(errors);
        }
    }

    private ResponseItemJson mapToResponse(ProductEntity product) {
        return ResponseItemJson.builder()
                .publicId(product.getPublicId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .imageURL("/imageitem/" + product.getPublicId())
                //.category(product.getCategory().toString())
                .quantity(product.getQuantity())
                .mimeType(product.getMimeType())
                .longDescription(product.getLongDescription())
                .sku(product.getSku())
                .size(product.getSize())
                .itemCondition(product.getItemCondition())
                .storageLocation(product.getStorageLocation())
                .build();
    }
}