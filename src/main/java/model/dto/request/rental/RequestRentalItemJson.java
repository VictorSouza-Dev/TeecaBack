package model.dto.request.rental;

import lombok.Data;

import java.util.UUID;

@Data
public class RequestRentalItemJson {
    private UUID itemPublicId;
    private int quantity;
    private String observation;
}