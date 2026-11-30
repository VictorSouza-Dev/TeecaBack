package shared.handler.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.List;

public class ImageValidator implements ConstraintValidator<ValidImage, FileUpload> {

    private long maxSize;
    private List<String> allowedTypes;

    @Override
    public void initialize(ValidImage annotation) {
       this.maxSize = annotation.maxSize();
       this.allowedTypes = Arrays.asList(annotation.allowedTypes());
    }

    @Override
    public boolean isValid(FileUpload fileUpload, ConstraintValidatorContext context) {
        // A obrigatoriedade é regra do cadastro (ProductValidator): na edição a imagem é opcional
        if(fileUpload == null){
            return true;
        }

        if (fileUpload.size() > maxSize){
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("A imagem excede o tamanho maximo permitido.")
                    .addConstraintViolation();

            return false;
        }

        if (!allowedTypes.contains(fileUpload.contentType())) {
            return false;
        }

        try {
            File file = fileUpload.uploadedFile().toFile();
            BufferedImage image = ImageIO.read(file);

            if (image == null) {
                return false;
            }

            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
