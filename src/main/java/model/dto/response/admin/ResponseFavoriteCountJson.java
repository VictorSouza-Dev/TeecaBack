package model.dto.response.admin;

import java.util.UUID;

public record ResponseFavoriteCountJson(
        UUID publicId,
        String name,
        long favoriteCount
) {
}
