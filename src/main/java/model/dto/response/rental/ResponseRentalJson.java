package model.dto.response.rental;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ResponseRentalJson {
    private UUID publicId;
    private String projectName;
    private int totalItems;
    private int totalWeeks;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalPricePerWeek;
    private String firstItemImageUrl;
    private String status;
    private List<ResponseRentalProductJson> items;
}