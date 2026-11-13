package model.dto.response.item;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ResponseShortItemJson {
    private UUID publicId;
    private String name;
    private String imageUrl;
    private double price;
    private int quantity;
}
