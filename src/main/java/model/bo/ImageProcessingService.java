package model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import shared.exceptions.exceptionsBase.ImageProcessingException;
import shared.exceptions.exceptionsBase.NotFoundException;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ImageProcessingService {

    private static final int MIN_SHORT_SIDE = 800;
    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private static final int OUTPUT_SIZE = 900;
    private static final double QUALITY = 0.82;
    private static final long MAX_PIXELS = 25_000_000L;

    private final Path storageDirectory = Path.of("storage", "products");

    public String process(FileUpload image) {
        try {
            Files.createDirectories(storageDirectory);
            String fileName = UUID.randomUUID()
                    .toString()
                    .replace("-", "") + ".jpg";

            Path target = storageDirectory.resolve(fileName);

            Thumbnails.of(image.filePath().toFile())
                    .useExifOrientation(true)
                    .crop(Positions.CENTER)
                    .size(OUTPUT_SIZE, OUTPUT_SIZE)
                    .outputFormat("jpg")
                    .outputQuality(QUALITY)
                    .toFile(target.toFile());

            return fileName;

        } catch (IOException ex) {
            throw new ImageProcessingException("Falha ao salvar a imagem.", ex);
        }
    }

    public List<String> validate(FileUpload image) {
        var errors = new ArrayList<String>();

        if (image == null || image.size() == 0) {
            errors.add("A imagem é obrigatória.");
            return errors;
        }

        if (image.size() > MAX_BYTES) {
            errors.add("A imagem excede o limite de 10 MB.");
        }

        try (var in = ImageIO.createImageInputStream(image.filePath().toFile())) {
            if (in == null) {
                errors.add("Arquivo de imagem inválido.");
                return errors;
            }

            var readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) {
                errors.add("Arquivo de imagem inválido.");
                return errors;
            }

            var reader = readers.next();
            try {
                reader.setInput(in);
                int w = reader.getWidth(0);
                int h = reader.getHeight(0);

                if (Math.min(w, h) < MIN_SHORT_SIDE) {
                    errors.add("Resolução mínima de 800px no menor lado.");
                }
                if ((long) w * h > MAX_PIXELS) {
                    errors.add("Dimensões da imagem excedem o limite permitido.");
                }
            } finally {
                reader.dispose();
            }
        } catch (IOException ex) {
            errors.add("Não foi possível ler a imagem.");
        }

        return errors;
    }

    public Path resolve(String fileName) {
        var base = storageDirectory.toAbsolutePath().normalize();
        var path = base.resolve(fileName).normalize();
        if (!path.startsWith(base)) {
            throw new NotFoundException("Imagem não encontrada.");
        }
        return path;
    }
}