package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import model.dao.ItemDAO;
import model.dto.response.dashboard.ResponseDashboardJson;
import model.mapper.ItemMapper;

@RequestScoped
public class DashboardBO {

    @Inject
    ItemDAO itemDAO;
    @Inject
    ItemMapper itemMapper;

    public ResponseDashboardJson getDashboard(){
        var itens = itemDAO.findAll().stream()
                .map(itemMapper::toResponseShort)
                .toList();

        itens.forEach(i -> {
            i.setImageUrl("/imageitem/" + i.getPublicId());
        });

        return ResponseDashboardJson.builder()
                .itens(itens)
                .build();

    }
}
