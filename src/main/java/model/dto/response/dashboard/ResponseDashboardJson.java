package model.dto.response.dashboard;

import lombok.Builder;
import lombok.Data;
import model.dto.response.product.ResponseShortProductJson;

import java.util.List;

@Data
@Builder
public class ResponseDashboardJson {
    List<ResponseShortProductJson> products;
}
