package model.dto.request.rental;

import lombok.Data;

import java.util.UUID;

@Data
public class RequestAddProductJson {
    private UUID productId;
    private int quantity;
    private String observation;
}
