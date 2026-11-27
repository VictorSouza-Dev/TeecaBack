package model.dto.response.category;

import java.util.UUID;

public record ResponseCreateCategoryJson(
        UUID publicId,
        String name
) {
}
