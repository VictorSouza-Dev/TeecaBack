//package model.bo;
//
//import jakarta.enterprise.context.ApplicationScoped;
//import jakarta.inject.Inject;
//import jakarta.transaction.Transactional;
//import model.dao.ProductDAO;
//import model.dao.RentalDAO;
//import model.dto.request.rental.RequestAddProductJson;
//import model.dto.request.rental.RequestRentalProductJson;
//import model.dto.request.rental.RequestRentalJson;
//import model.dto.request.cart.RequestCreateCartJson;
//import model.dto.response.rental.RequestUpdateRentalJson;
//import model.dto.response.rental.ResponseRentalProductJson;
//import model.dto.response.rental.ResponseRentalJson;
//import model.entity.ProductEntity;
//import model.entity.RentalEntity;
//import model.entity.RentalProductEntity;
//import model.entity.enums.Status;
//import shared.exceptions.exceptionsBase.ErrorOnValidationException;
//import shared.exceptions.exceptionsBase.InsufficientStockException;
//import shared.exceptions.exceptionsBase.NotFoundException;
//import java.time.LocalDate;
//import java.time.temporal.ChronoUnit;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@ApplicationScoped
//public class RentalBO {
//
//    @Inject
//    RentalDAO rentalDAO;
//
//    @Inject
//    UserBO userBO;
//
//    @Inject
//    ProductDAO productDao;
//
//    @Transactional
//    public ResponseRentalJson createNewCart(RequestCreateCartJson request) {
//        var user = userBO.getUserProfile();
//
//        RentalEntity rental = new RentalEntity();
//        rental.setUser(user);
//        rental.setStatus(Status.EM_ANDAMENTO);
//        rental.setStartDate(request.getStartDate());
//        rental.setEndDate(request.getEndDate());
//
//        List<RentalProductEntity> rentalItems = new ArrayList<>();
//
//        if (request.getItems() != null) {
//            for (var requestItem : request.getItems()) {
//                ProductEntity product = productDao.findByPublicId(requestItem.getItemPublicId()).orElse(null);
//
//                if (product == null) {
//                    throw new NotFoundException("Item não encontrado");
//                }
//
//                if (product.getQuantity() < requestItem.getQuantity()) {
//                    throw new ErrorOnValidationException(List.of("Quantidade insuficiente para o item: " + product.getName()));
//                }
//
//                RentalProductEntity rentalProduct = new RentalProductEntity();
//                rentalProduct.setRental(rental);
//                rentalProduct.setProduct(product);
//                rentalProduct.setQuantity(requestItem.getQuantity());
//                rentalProduct.setPriceAtRental(product.getPrice());
//
//                rentalItems.add(rentalProduct);
//
//                product.setQuantity(product.getQuantity() - requestItem.getQuantity());
//                productDao.update(product);
//            }
//        }
//
//        rental.setProducts(rentalItems);
//        rentalDAO.save(rental);
//
//        return mapToResponse(rental);
//    }
//
//    @Transactional
//    public ResponseRentalJson update(UUID publicId, RequestUpdateRentalJson request) {
//        RentalEntity rental = rentalDAO.getByPublicId(publicId);
//
//        if (rental == null) {
//            throw new NotFoundException("Carrinho não encontrado.");
//        }
//
//        rental.setProjectName(request.getProjectName());
//        rental.setStartDate(request.getStartDate());
//        rental.setEndDate(request.getEndDate());
//
//        rentalDAO.update(rental);
//
//        return mapToResponse(rental);
//    }
//
//    @Transactional
//    public ResponseRentalJson createProjectWithItem(RequestCreateCartJson request) {
//        var user = userBO.getUserProfile();
//
//        RentalEntity rental = new RentalEntity();
//        rental.setUser(user);
//        rental.setStatus(Status.EM_ANDAMENTO);
//
//        LocalDate startDate = request.getStartDate() != null
//                ? request.getStartDate()
//                : LocalDate.now();
//
//        LocalDate endDate = request.getEndDate() != null
//                ? request.getEndDate()
//                : startDate.plusWeeks(1);
//
//        rental.setStartDate(startDate);
//        rental.setEndDate(endDate);
//        rental.setProjectName(request.getProjectName());
//
//        List<RentalProductEntity> rentalItems = new ArrayList<>();
//
//        if (request.getItems() == null || request.getItems().isEmpty()) {
//            throw new ErrorOnValidationException(List.of("Nenhum item informado para o projeto."));
//        }
//
//        var firstRequestItem = request.getItems().get(0);
//        ProductEntity product = productDao.findByPublicId(firstRequestItem.getItemPublicId()).orElse(null);
//
//        if (product == null) {
//            throw new NotFoundException("Produto não encontrado");
//        }
//
//        if (product.getQuantity() < 1) {
//            throw new ErrorOnValidationException(List.of("Quantidade insuficiente para o item: " + product.getName()));
//        }
//
//        RentalProductEntity rentalItem = new RentalProductEntity();
//        rentalItem.setRental(rental);
//        rentalItem.setProduct(product);
//        rentalItem.setQuantity(1);
//        rentalItem.setPriceAtRental(product.getPrice());
//        rentalItem.setObservation(request.getObservation());
//
//        rentalItems.add(rentalItem);
//        rental.setProducts(rentalItems);
//
//        product.setQuantity(product.getQuantity() - 1);
//        productDao.update(product);
//
//        rentalDAO.save(rental);
//
//        return mapToResponse(rental);
//    }
//
//    @Transactional
//    public void addItem(UUID publicId, RequestAddProductJson request) {
//        var rental = rentalDAO.getByPublicId(publicId);
//        if (rental == null) {
//            throw new NotFoundException("Carrinho não encontrado.");
//        }
//
//        var product = productDao.findByPublicId(request.getProductId()).orElse(null);
//        if (product == null) {
//            throw new NotFoundException("Produto não encontrado.");
//        }
//
//        var currentQuantity = product.getQuantity();
//
//        if (currentQuantity < request.getQuantity()) {
//            throw new InsufficientStockException();
//        }
//
//        product.setQuantity(currentQuantity - request.getQuantity());
//
//        var rentalItem = new RentalProductEntity();
//        rentalItem.setProduct(product);
//        rentalItem.setQuantity(request.getQuantity());
//        rentalItem.setPriceAtRental(product.getPrice());
//        rentalItem.setObservation(request.getObservation());
//        rentalItem.setRental(rental);
//
//        if (rental.getProducts() == null) {
//            rental.setProducts(new ArrayList<>());
//        }
//        rental.getProducts().add(rentalItem);
//
//        productDao.update(product);
//        rentalDAO.update(rental);
//    }
//
//    public ResponseRentalJson getByPublicId(UUID publicId) {
//        RentalEntity rental = rentalDAO.getByPublicId(publicId);
//
//        if (rental == null) {
//            throw new NotFoundException("Carrinho não encontrado.");
//        }
//
//        List<ResponseRentalProductJson> items = rental.getProducts() != null
//                ? rental.getProducts().stream().map(this::mapRentalItem).toList()
//                : new ArrayList<>();
//
//        int totalItems = items.stream()
//                .mapToInt(ResponseRentalProductJson::getQuantity)
//                .sum();
//
//        double totalPrice = items.stream()
//                .mapToDouble(i -> i.getPrice() * i.getQuantity())
//                .sum();
//
//        int totalWeeks = calculateWeeks(rental.getStartDate(), rental.getEndDate());
//
//        return ResponseRentalJson.builder()
//                .publicId(rental.getPublicId())
//                .projectName(rental.getProjectName())
//                .startDate(rental.getStartDate())
//                .endDate(rental.getEndDate())
//                .status(rental.getStatus().name())
//                .totalItems(totalItems)
//                .totalWeeks(totalWeeks)
//                .totalPricePerWeek(totalPrice)
//                .items(items)
//                .build();
//    }
//
//    private ResponseRentalProductJson mapRentalItem(RentalProductEntity rentalItem) {
//        ProductEntity product = rentalItem.getProduct();
//
//        return ResponseRentalProductJson.builder()
//                .publicId(rentalItem.getPublicId())
//                .productName(product.getName())
//                .imageUrl("/imageitem/" + product.getPublicId())
//                .quantity(rentalItem.getQuantity())
//                .price(rentalItem.getPriceAtRental())
//                //.category(product.getCategory() != null ? product.getCategory().name() : null)
//                .size(product.getSize())
//                .observation(rentalItem.getObservation())
//                .build();
//    }
//
//    @Transactional
//    public ResponseRentalJson createEmptyProject(RequestCreateCartJson request) {
//        var user = userBO.getUserProfile();
//
//        RentalEntity rental = new RentalEntity();
//        rental.setUser(user);
//        rental.setStatus(Status.EM_ANDAMENTO);
//
//        LocalDate startDate = request.getStartDate() != null
//                ? request.getStartDate()
//                : LocalDate.now();
//
//        LocalDate endDate = request.getEndDate() != null
//                ? request.getEndDate()
//                : startDate.plusWeeks(1);
//
//        rental.setStartDate(startDate);
//        rental.setEndDate(endDate);
//        rental.setProjectName(request.getProjectName());
//        rental.setProducts(new ArrayList<>());
//
//        rentalDAO.save(rental);
//
//        return mapToResponse(rental);
//    }
//
//    public List<ResponseRentalJson> listCartsByUser() {
//        var user = userBO.getUserProfile();
//
//        var result = rentalDAO.findCartsByUserPublicId(user.getPublicId());
//
//        var rtornar = result.stream()
//                .map(this::mapToResponse)
//                .collect(Collectors.toList());
//
//        return rtornar;
//    }
//
//    public List<ResponseRentalJson> listCartsByUser(UUID userPublicId) {
//        return rentalDAO.findCartsByUserPublicId(userPublicId).stream()
//                .map(this::mapToResponse)
//                .collect(Collectors.toList());
//    }
//
//    private ResponseRentalJson mapToResponse(RentalEntity rental) {
//        int totalItems = 0;
//        double totalPricePerWeek = 0;
//        String firstItemImageUrl = "/imageitem/" + rental.getPublicId();
//
//        if (rental.getProducts() != null && !rental.getProducts().isEmpty()) {
//            totalItems = rental.getProducts().stream()
//                    .mapToInt(RentalProductEntity::getQuantity)
//                    .sum();
//
//            totalPricePerWeek = rental.getProducts().stream()
//                    .mapToDouble(item -> item.getQuantity() * item.getPriceAtRental())
//                    .sum();
//
//            var firstItem = rental.getProducts().get(0);
//            var product = firstItem.getProduct();
//            if (product != null) {
//                firstItemImageUrl = "/imageitem/" + product.getPublicId();
//            }
//        }
//
//        int totalWeeks = calculateWeeks(rental.getStartDate(), rental.getEndDate());
//
//        return ResponseRentalJson.builder()
//                .publicId(rental.getPublicId())
//                .totalItems(totalItems)
//                .projectName(rental.getProjectName())
//                .totalWeeks(totalWeeks)
//                .totalPricePerWeek(totalPricePerWeek)
//                .firstItemImageUrl(firstItemImageUrl)
//                .status(rental.getStatus().name())
//                .build();
//    }
//
//    private int calculateWeeks(LocalDate startDate, LocalDate endDate) {
//        if (startDate != null && endDate != null) {
//            long days = ChronoUnit.DAYS.between(startDate, endDate);
//            return Math.max(1, (int) Math.ceil(days / 7.0));
//        }
//        return 1;
//    }
//
//    private void validate(RequestRentalJson request) {
//        var errors = new ArrayList<String>();
//
//        if (request == null) {
//            errors.add("Requisição inválida");
//            throw new ErrorOnValidationException(errors);
//        }
//
//        if (request.getStartDate() == null) {
//            errors.add("Data de início é obrigatória");
//        }
//
//        if (request.getEndDate() == null) {
//            errors.add("Data de término é obrigatória");
//        }
//
//        if (request.getStartDate() != null
//                && request.getEndDate() != null
//                && request.getEndDate().isBefore(request.getStartDate())) {
//            errors.add("A data de término não pode ser anterior à data de início");
//        }
//
//        if (request.getItems() == null || request.getItems().isEmpty()) {
//            errors.add("A locação deve possuir pelo menos um item");
//        } else {
//            for (RequestRentalProductJson item : request.getItems()) {
//                if (item.getItemPublicId() == null) {
//                    errors.add("O identificador do item é obrigatório");
//                }
//
//                if (item.getQuantity() <= 0) {
//                    errors.add("A quantidade do item deve ser maior que zero");
//                }
//            }
//        }
//
//        if (!errors.isEmpty()) {
//            throw new ErrorOnValidationException(errors);
//        }
//    }
//
//    @Transactional
//    public void delete(UUID publicId) {
//        var rental = rentalDAO.getByPublicId(publicId);
//
//        if (rental == null) {
//            throw new NotFoundException("Carrinho não encontrado para o ID fornecido: " + publicId);
//        }
//
//        rentalDAO.delete(rental);
//    }
//}