package model.dto.response.dashboard;

import lombok.Builder;
import lombok.Data;
import model.dto.response.item.ResponseShortItemJson;

import java.util.List;

@Data
@Builder
public class ResponseDashboardJson {
    List<ResponseShortItemJson> itens;
}
