package model.dto.response.rental;

import model.entity.enums.Status;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class ResponseRentalDetailsJson {
    UUID publicId;
    String projectName;
    LocalDate startDate;
    LocalDate endDate;
    Status status;
    List<ResponseRentalJson> items;
}
