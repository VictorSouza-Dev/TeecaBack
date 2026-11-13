package model.dto.request.item;

import lombok.Data;
import model.entity.enums.Category;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import shared.handler.validation.ValidImage;

@Data
public class RequestItemJson {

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

 @RestForm
 public Category category;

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