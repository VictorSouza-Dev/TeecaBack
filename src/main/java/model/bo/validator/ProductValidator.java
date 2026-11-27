package model.bo.validator;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import model.bo.ImageProcessingService;
import model.dto.request.product.RequestProductJson;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ProductValidator {
    @Inject
    ImageProcessingService imageProcessingBO;

    public List<String> validate(RequestProductJson request, boolean imageRequired) {
        var errors = new ArrayList<String>();

        if (request.getPrice() == null || request.getPrice() <= 0) {
            errors.add("O preço do item deve ser maior do que zero");
        }
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            errors.add("A quantidade em estoque deve ser maior do que zero");
        }
        if (imageRequired || request.getImage() != null) {
            errors.addAll(imageProcessingBO.validate(request.getImage()));
        }
        return errors;
    }

    public void validateOrThrow(RequestProductJson request, boolean imageRequired) {
        var errors = validate(request, imageRequired);
        if (!errors.isEmpty()) throw new ErrorOnValidationException(errors);
    }
}
