package model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.ItemDAO;
import model.dto.request.item.RequestItemJson;
import model.dto.response.item.ResponseItemJson;
import model.entity.ItemEntity;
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
    ItemDAO itemDAO;

    @Transactional
    public ResponseItemJson add(RequestItemJson request){
        validate(request);
        ItemEntity item = new ItemEntity();
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setQuantity(request.getQuantity());
        item.setCategory(request.getCategory());
        item.setLongDescription(request.getLongDescription());
        item.setSku(request.getSku());
        item.setSize(request.getSize());
        item.setItemCondition(request.getItemCondition());
        item.setStorageLocation(request.getStorageLocation());

        if (request.getImage() != null) {
            item.setImageData(getImageData(request.getImage()));
            item.setMimeType(request.getImage().contentType());
        }

        itemDAO.save(item);

        return mapToResponse(item);
    }

    @Transactional
    public List<ResponseItemJson> listAll() {
        var ressult =  itemDAO.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return  ressult;
    }

    @Transactional
    public ItemEntity getImage(UUID id){
        var result = itemDAO.getByUUID(id);

        if (result == null){
            throw new NotFoundException("Item not found");
        }

        return result;
    }

    public ResponseItemJson findByUUID(UUID id) {
        var result = itemDAO.getByUUID(id);
        if (result == null) {
            throw new NotFoundException("Item não encontrado.");
        }
        return mapToResponse(result);
    }

    public ResponseItemJson findById(Long id) {
        ItemEntity item = itemDAO.findById(id);
        if (item == null) {
            throw new NotFoundException("Item não encontrado.");
        }
        return mapToResponse(item);
    }

    @Transactional
    public ResponseItemJson update(Long id, RequestItemJson request) {
        validate(request);

        ItemEntity item = itemDAO.findById(id);
        if (item == null) {
            throw new NotFoundException("Item não encontrado para atualização.");
        }

        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setQuantity(request.getQuantity());
        item.setCategory(request.getCategory());
        item.setLongDescription(request.getLongDescription());
        item.setSku(request.getSku());
        item.setSize(request.getSize());
        item.setItemCondition(request.getItemCondition());
        item.setStorageLocation(request.getStorageLocation());

        if (request.getImage() != null) {
            item.setImageData(getImageData(request.getImage()));
            item.setMimeType(request.getImage().contentType());
        }

        itemDAO.update(item);

        return mapToResponse(item);
    }

    @Transactional
    public void delete(UUID publicId) {
        ItemEntity item = itemDAO.getByUUID(publicId);
        if (item == null) {
            throw new NotFoundException("Item não encontrado para exclusão.");
        }
        itemDAO.delete(item);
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

    private ResponseItemJson mapToResponse(ItemEntity item) {
        return ResponseItemJson.builder()
                .publicId(item.getPublicId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .imageURL("/imageitem/" + item.getPublicId())
                .category(item.getCategory().toString())
                .quantity(item.getQuantity())
                .mimeType(item.getMimeType())
                .longDescription(item.getLongDescription())
                .sku(item.getSku())
                .size(item.getSize())
                .itemCondition(item.getItemCondition())
                .storageLocation(item.getStorageLocation())
                .build();
    }
}