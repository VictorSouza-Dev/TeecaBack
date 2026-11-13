package shared.handler.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ImageValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidImage {
    String message() default "Imagem inválida. Certifique-se de que é um formato aceito (JPEG/PNG) e não está corrompida.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    long maxSize() default 5 * 1024 * 1024;
    String[] allowedTypes() default {"image/jpeg", "image/png", "image/webp"};
}