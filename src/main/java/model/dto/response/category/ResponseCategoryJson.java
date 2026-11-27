package model.dto.response.category;

import java.util.UUID;

public record ResponseCategoryJson(
        UUID publicId,
        String name
){ }
