package model.dto.response.rental;

import lombok.Data;

import java.util.UUID;

@Data
public class ResponseRentalSummaryJson {
    UUID publicId;
    String projectName;
    int totalItems;
    int totalWeeks;
    double totalPricePerWeek;
    String firstItemImageUrl;
    String status;
}
