package model.dto.response.product;

import java.io.File;

public record  ProductImageJson(
        File file,
        String mimeType
){}
