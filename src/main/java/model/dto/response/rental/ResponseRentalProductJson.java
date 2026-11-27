package model.dto.response.rental;


import jdk.jfr.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseRentalProductJson {
    private UUID publicId;
    private String productName;
    private String imageUrl;
    private Integer quantity;
    private Double price;
    private Category category;
    private String size;
    private String observation;
}
