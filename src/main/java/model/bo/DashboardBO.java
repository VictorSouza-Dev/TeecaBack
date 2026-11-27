package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import model.dao.ProductDAO;
import model.dto.response.dashboard.ResponseDashboardJson;
import model.mapper.ProductMapper;

@RequestScoped
public class DashboardBO {

    @Inject
    ProductDAO productDao;
    @Inject
    ProductMapper productMapper;

    public ResponseDashboardJson getDashboard(){
        var itens = productDao.findAll().stream()
                .map(productMapper::toResponseShort)
                .toList();

        itens.forEach(i -> {
            i.setImageUrl("/imageitem/" + i.getPublicId());
        });

        return ResponseDashboardJson.builder()
                .products(itens)
                .build();

    }
}
