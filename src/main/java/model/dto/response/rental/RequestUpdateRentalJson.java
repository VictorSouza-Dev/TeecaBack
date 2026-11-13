package model.dto.response.rental;

import lombok.Data;

import java.time.LocalDate;

@Data
public class RequestUpdateRentalJson {
    private String projectName;
    private LocalDate startDate;
    private LocalDate endDate;
}
