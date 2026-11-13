package model.dto.response.item;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ResponseItemJson {
    private UUID publicId;
    private String name;
    private String description;
    private String longDescription;
    private double price;
    private int quantity;
    private String category;
    private String imageURL;
    private String mimeType;
    private String sku;
    private String size;
    private String itemCondition;
    private String storageLocation;
}