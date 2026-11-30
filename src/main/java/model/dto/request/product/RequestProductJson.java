package model.dto.request.product;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import shared.validation.ValidImage;

import java.util.List;
import java.util.UUID;

@Data
public class RequestProductJson {

 @RestForm
 @NotBlank(message = "O nome do produto é obrigatório")
 @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres")
 public String name;

 @RestForm
 @Size(max = 255, message = "A descrição curta deve ter no máximo 255 caracteres")
 public String description;

 @RestForm
 @Size(max = 10000, message = "A descrição completa deve ter no máximo 10000 caracteres")
 public String longDescription;

 // @DecimalMax também recusa NaN e Infinity, que @Positive deixaria passar.
 @RestForm
 @NotNull(message = "O preço do item deve ser maior do que zero")
 @Positive(message = "O preço do item deve ser maior do que zero")
 @DecimalMax(value = "99999999.99", message = "O preço do item deve ser no máximo 99999999.99")
 public Double price;

 @RestForm
 @NotNull(message = "A quantidade em estoque é obrigatória e não pode ser negativa")
 @PositiveOrZero(message = "A quantidade em estoque é obrigatória e não pode ser negativa")
 public Integer quantity;

 @RestForm
 public UUID categoryId;

 @RestForm
 @Size(max = 100, message = "Selecione no máximo 100 categorias")
 public List<UUID> categoryIds;

 @RestForm
 @Size(max = 255, message = "O SKU deve ter no máximo 255 caracteres")
 public String sku;

 @RestForm
 @Size(max = 255, message = "O tamanho deve ter no máximo 255 caracteres")
 public String size;

 @RestForm
 @Size(max = 255, message = "O estado de conservação deve ter no máximo 255 caracteres")
 public String itemCondition;

 @RestForm
 @Size(max = 255, message = "A localização no estoque deve ter no máximo 255 caracteres")
 public String storageLocation;

 @RestForm
 @ValidImage
 public FileUpload image;
}
