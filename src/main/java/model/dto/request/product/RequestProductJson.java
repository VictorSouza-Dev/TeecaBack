package model.dto.request.product;

import lombok.Data;
import model.entity.CategoryEntity;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import shared.handler.validation.ValidImage;

import java.util.List;
import java.util.UUID;

@Data
public class RequestProductJson {

 @RestForm
 public String name;

 @RestForm
 public String description;

 @RestForm
 public String longDescription;

 @RestForm
 public Double price;

 @RestForm
 public Integer quantity;

 /** Mantido por compatibilidade; prefira categoryIds. */
 @RestForm
 public UUID categoryId;

 @RestForm
 public List<UUID> categoryIds;

 @RestForm
 public String sku;

 @RestForm
 public String size;

 @RestForm
 public String itemCondition;

 @RestForm
 public String storageLocation;

 @RestForm
 @ValidImage
 public FileUpload image;
}