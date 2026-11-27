package model.dto.response.product;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ResponseShortProductJson {
    private UUID publicId;
    private String name;
    private String imageUrl;
    private double price;
    private int quantity;
}
