package model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.ItemDAO;
import model.dao.RentalDAO;
import model.dto.request.rental.RequestAddItemJson;
import model.dto.request.rental.RequestRentalItemJson;
import model.dto.request.rental.RequestRentalJson;
import model.dto.response.rental.RequestCreateRentalJson;
import model.dto.response.rental.RequestUpdateRentalJson;
import model.dto.response.rental.ResponseRentalItemJson;
import model.dto.response.rental.ResponseRentalJson;
import model.entity.ItemEntity;
import model.entity.RentalEntity;
import model.entity.RentalItemEntity;
import model.entity.enums.Status;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;
import shared.exceptions.exceptionsBase.InsufficientStockException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class RentalBO {

    @Inject
    RentalDAO rentalDAO;
    @Inject
    UserBO userBO;
    @Inject
    ItemDAO itemDAO;


    @Transactional
    public ResponseRentalJson createNewCart(RequestCreateRentalJson request) {

        var user = userBO.getUserProfile();

        RentalEntity rental = new RentalEntity();
        rental.setUser(user);
        rental.setStatus(Status.EM_ANDAMENTO);
        rental.setStartDate(request.getStartDate());
        rental.setEndDate(request.getEndDate());

        List<RentalItemEntity> rentalItems = new ArrayList<>();

        for (var requestItem : request.getItems()) {

            ItemEntity item = itemDAO.getByUUID(requestItem.getItemPublicId());

            if (item == null){
                throw new NotFoundException("Item não encontrado");
            }

            if (item.getQuantity() < requestItem.getQuantity()) {
                throw new ErrorOnValidationException(List.of("Quantidade insuficiente para o item: " + item.getName()));
            }

            RentalItemEntity rentalItem = new RentalItemEntity();
            rentalItem.setRental(rental);
            rentalItem.setItem(item);
            rentalItem.setQuantity(requestItem.getQuantity());
            rentalItem.setPriceAtRental(item.getPrice());

            rentalItems.add(rentalItem);

            item.setQuantity(item.getQuantity() - requestItem.getQuantity());
        }

        rental.setItems(rentalItems);

        rentalDAO.save(rental);

        return mapToResponse(rental);
    }

    @Transactional
    public ResponseRentalJson update(UUID publicId, RequestUpdateRentalJson request) {

        RentalEntity rental = rentalDAO.getByPublicId(publicId);

        if (rental == null) {
            throw new NotFoundException("Carrinho não encontrado.");
        }

        rental.setProjectName(request.getProjectName());
        rental.setStartDate(request.getStartDate());
        rental.setEndDate(request.getEndDate());

        rentalDAO.update(rental);

        return mapToResponse(rental);
    }

    @Transactional
    public ResponseRentalJson createProjectWithItem(RequestCreateRentalJson request) {
        var user = userBO.getUserProfile();

        RentalEntity rental = new RentalEntity();
        rental.setUser(user);
        rental.setStatus(Status.EM_ANDAMENTO);

        LocalDate startDate = request.getStartDate() != null
                ? request.getStartDate()
                : LocalDate.now();

        LocalDate endDate = request.getEndDate() != null
                ? request.getEndDate()
                : startDate.plusWeeks(1);

        rental.setStartDate(startDate);
        rental.setEndDate(endDate);

        rental.setProjectName(request.getProjectName());

        List<RentalItemEntity> rentalItems = new ArrayList<>();

        var publicIdItem = request.getItems().stream().findFirst();

        ItemEntity item = itemDAO.getByUUID(publicIdItem.get().getItemPublicId());
        if (item == null) {
            throw new NotFoundException("Produto não encontrado");
        }

        if (item.getQuantity() < 1) {
            throw new ErrorOnValidationException(List.of("Quantidade insuficiente para o item: " + item.getDescription()));
        }

        RentalItemEntity rentalItem = new RentalItemEntity();
        rentalItem.setRental(rental);
        rentalItem.setItem(item);
        rentalItem.setQuantity(1);
        rentalItem.setPriceAtRental(item.getPrice());
        rentalItem.setObservation(request.getObservation());

        rentalItems.add(rentalItem);
        rental.setItems(rentalItems);

        item.setQuantity(item.getQuantity() - 1);

        rentalDAO.save(rental);

        return mapToResponse(rental);
    }

    @Transactional
    public void addItem(UUID publicId, RequestAddItemJson request) {
        var rental = rentalDAO.getByPublicId(publicId);
        var item = itemDAO.getByUUID(request.getProductId());

        var itemQuantity = item.getQuantity();

        if(itemQuantity < request.getQuantity()){
            throw new InsufficientStockException();
        }

        item.setQuantity(itemQuantity - request.getQuantity());


        var rentalItem = new RentalItemEntity();
        rentalItem.setItem(item);
        rentalItem.setQuantity(request.getQuantity());
        rentalItem.setPriceAtRental(item.getPrice());
        rentalItem.setObservation(request.getObservation());
        rentalItem.setRental(rental);

        rental.getItems().add(rentalItem);

        itemDAO.update(item);
        rentalDAO.update(rental);

    }

    public ResponseRentalJson getByPublicId(UUID publicId) {

        RentalEntity rental = rentalDAO.getByPublicId(publicId);

        List<ResponseRentalItemJson> items = rental.getItems()
                .stream()
                .map(this::mapRentalItem)
                .toList();

        int totalItems = items.stream()
                .mapToInt(ResponseRentalItemJson::getQuantity)
                .sum();

        double totalPrice = items.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();

        long totalWeeks = 1;

        if (rental.getStartDate() != null && rental.getEndDate() != null) {
            totalWeeks = ChronoUnit.WEEKS.between(
                    rental.getStartDate(),
                    rental.getEndDate());

            if (totalWeeks <= 0)
                totalWeeks = 1;
        }

        return ResponseRentalJson.builder()
                .publicId(rental.getPublicId())
                .projectName(rental.getProjectName())
                .startDate(rental.getStartDate())
                .endDate(rental.getEndDate())
                .status(rental.getStatus().name())
                .totalItems(totalItems)
                .totalWeeks((int) totalWeeks)
                .totalPricePerWeek(totalPrice)
                .items(items)
                .build();
    }

    private ResponseRentalItemJson mapRentalItem(RentalItemEntity rentalItem) {

        ItemEntity item = rentalItem.getItem();

        return ResponseRentalItemJson.builder()
                .publicId(rentalItem.getPublicId())
                .productName(item.getName())
                .imageUrl("/imageitem/" + item.getPublicId())
                .quantity(rentalItem.getQuantity())
                .price(rentalItem.getPriceAtRental())
                .category(item.getCategory().name())
                .size(item.getSize())
                .observation(rentalItem.getObservation())
                .build();
    }

    @Transactional
    public ResponseRentalJson createEmptyProject(RequestCreateRentalJson request) {
        var user = userBO.getUserProfile();

        RentalEntity rental = new RentalEntity();
        rental.setUser(user);
        rental.setStatus(Status.EM_ANDAMENTO);

        LocalDate startDate = request.getStartDate() != null
                ? request.getStartDate()
                : LocalDate.now();

        LocalDate endDate = request.getEndDate() != null
                ? request.getEndDate()
                : startDate.plusWeeks(1);

        rental.setStartDate(startDate);
        rental.setEndDate(endDate);
        rental.setProjectName(request.getProjectName());
        rental.setItems(new ArrayList<>());

        rentalDAO.save(rental);

        return mapToResponse(rental);
    }

    public List<ResponseRentalJson> listCartsByUser() {
        var user = userBO.getUserProfile();

        return rentalDAO.findCartsByUserPublicId(user.getUserIdentifier()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ResponseRentalJson> listCartsByUser(UUID userPublicId) {
        return rentalDAO.findCartsByUserPublicId(userPublicId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ResponseRentalJson mapToResponse(RentalEntity rental) {

        int totalItems = 0;
        double totalPricePerWeek = 0;
        String firstItemImageUrl = "/imageitem/" + rental.getPublicId();

        if (rental.getItems() != null && !rental.getItems().isEmpty()) {

            totalItems = rental.getItems().stream()
                    .mapToInt(RentalItemEntity::getQuantity)
                    .sum();

            totalPricePerWeek = rental.getItems().stream()
                    .mapToDouble(item -> item.getQuantity() * item.getPriceAtRental())
                    .sum();

            var firstItem = rental.getItems().get(0);
            var item = firstItem.getItem();
            if(item != null) {
                firstItemImageUrl = "/imageitem/" + item.getPublicId();
            }
        }

        int totalWeeks = 1;

        if (rental.getStartDate() != null && rental.getEndDate() != null) {

            long days = ChronoUnit.DAYS.between(
                    rental.getStartDate(),
                    rental.getEndDate());

            totalWeeks = Math.max(1, (int) Math.ceil(days / 7.0));
        }

        return ResponseRentalJson.builder()
                .publicId(rental.getPublicId())
                .totalItems(totalItems)
                .projectName(rental.getProjectName())
                .totalWeeks(totalWeeks)
                .totalPricePerWeek(totalPricePerWeek)
                .firstItemImageUrl(firstItemImageUrl)
                .status(rental.getStatus().name())
                .build();
    }

    private void validate(RequestRentalJson request) {
        var errors = new ArrayList<String>();

        if (request == null) {
            errors.add("Requisição inválida");
        }

        if (request.getStartDate() == null) {
            errors.add("Data de início é obrigatória");
        }

        if (request.getEndDate() == null) {
            errors.add("Data de término é obrigatória");
        }

        if (request.getStartDate() != null
                && request.getEndDate() != null
                && request.getEndDate().isBefore(request.getStartDate())) {
            errors.add("A data de término não pode ser anterior à data de início");
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            errors.add("A locação deve possuir pelo menos um item");
        }

        for (RequestRentalItemJson item : request.getItems()) {

            if (item.getItemPublicId() == null) {
                errors.add("O identificador do item é obrigatório");
            }

            if (item.getQuantity() <= 0) {
                errors.add("A quantidade do item deve ser maior que zero");
            }
        }
        if(!errors.isEmpty()){
            throw new ErrorOnValidationException(errors);
        }
    }

    @Transactional
    public void delete(UUID publicId) {
        var rental = rentalDAO.getByPublicId(publicId);

        if (rental == null) {
            throw new NotFoundException("Carrinho não encontrado para o ID fornecido: " + publicId);
        }

        rentalDAO.delete(rental);
    }
}
