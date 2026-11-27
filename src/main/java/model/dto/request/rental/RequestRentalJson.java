package model.dto.request.rental;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class RequestRentalJson {

    @NotNull(message = "A data de início é obrigatória.")
    @FutureOrPresent(message = "A data de início não pode ser no passado.")
    private LocalDate startDate;

    @NotNull(message = "A data de término é obrigatória.")
    private LocalDate endDate;

    @NotEmpty(message = "A locação precisa ter pelo menos um item.")
    private List<RequestRentalProductJson> items;
}
