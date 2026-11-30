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
    /** Tamanho das colunas varchar padrão do produto. */
    private static final int MAX_TEXT_LENGTH = 255;

    @Inject
    ImageProcessingService imageProcessingBO;

    public List<String> validate(RequestProductJson request, boolean imageRequired) {
        var errors = new ArrayList<String>();

        if (request.getName() == null || request.getName().isBlank()) {
            errors.add("O nome do produto é obrigatório");
        }
        if (request.getPrice() == null || !Double.isFinite(request.getPrice()) || request.getPrice() <= 0) {
            errors.add("O preço do item deve ser maior do que zero");
        }
        if (request.getQuantity() == null || request.getQuantity() < 0) {
            errors.add("A quantidade em estoque é obrigatória e não pode ser negativa");
        }
        validateLength(errors, "O nome", request.getName());
        validateLength(errors, "A descrição curta", request.getDescription());
        validateLength(errors, "O SKU", request.getSku());
        validateLength(errors, "O tamanho", request.getSize());
        validateLength(errors, "O estado de conservação", request.getItemCondition());
        validateLength(errors, "A localização no estoque", request.getStorageLocation());
        if (imageRequired || request.getImage() != null) {
            errors.addAll(imageProcessingBO.validate(request.getImage()));
        }
        return errors;
    }

    public void validateOrThrow(RequestProductJson request, boolean imageRequired) {
        var errors = validate(request, imageRequired);
        if (!errors.isEmpty()) throw new ErrorOnValidationException(errors);
    }

    /** Remove espaços das pontas e trata campos vazios do formulário como não informados. */
    public void normalize(RequestProductJson request) {
        request.setName(blankToNull(request.getName()));
        request.setDescription(blankToNull(request.getDescription()));
        request.setLongDescription(blankToNull(request.getLongDescription()));
        request.setSku(blankToNull(request.getSku()));
        request.setSize(blankToNull(request.getSize()));
        request.setItemCondition(blankToNull(request.getItemCondition()));
        request.setStorageLocation(blankToNull(request.getStorageLocation()));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void validateLength(List<String> errors, String field, String value) {
        if (value != null && value.length() > MAX_TEXT_LENGTH) {
            errors.add(field + " deve ter no máximo " + MAX_TEXT_LENGTH + " caracteres");
        }
    }
}
