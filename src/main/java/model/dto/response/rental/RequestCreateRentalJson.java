package model.dto.response.rental;

import lombok.Data;
import model.dto.request.rental.RequestRentalItemJson;

import java.time.LocalDate;
import java.util.List;

@Data
public class RequestCreateRentalJson {
    private String projectName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String observation;
    private List<RequestRentalItemJson> items;
}
