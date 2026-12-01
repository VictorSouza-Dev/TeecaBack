package model.dto.response.product;

import lombok.Builder;
import lombok.Data;

import model.dto.response.category.ResponseCategoryJson;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ResponseProductJson {
    private UUID publicId;
    private String name;
    private String description;
    private String longDescription;
    private double price;
    private int quantity;
    private List<ResponseCategoryJson> categories;
    private String imageUrl;
    private String mimeType;
    private String sku;
    private String size;
    private String itemCondition;
    private String storageLocation;
    private Instant createdAt;
    private Instant updatedAt;
}