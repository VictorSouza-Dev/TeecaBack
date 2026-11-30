package model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import shared.exceptions.exceptionsBase.ImageProcessingException;
import shared.exceptions.exceptionsBase.NotFoundException;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@ApplicationScoped
public class ImageProcessingService {

    private static final double QUALITY = 0.82;
    private static final long MAX_PIXELS = 25_000_000L;
    private static final Logger LOG = Logger.getLogger(ImageProcessingService.class);

    /**
     * Regras de cada tipo de imagem. {@code formats} vazio aceita qualquer formato legível.
     */
    public record ImageSpec(Path directory, int minShortSide, long maxBytes, int outputSize, Set<String> formats) {
        public static final ImageSpec PRODUCT = new ImageSpec(
                Path.of("storage", "products"), 800, 10L * 1024 * 1024, 900, Set.of());

        public static final ImageSpec PROFILE_PHOTO = new ImageSpec(
                Path.of("storage", "users"), 200, 5L * 1024 * 1024, 400, Set.of("jpeg", "png"));
    }

    public String process(FileUpload image) {
        return process(image, ImageSpec.PRODUCT);
    }

    /** Recorta em quadrado, redimensiona e grava como JPEG. Retorna o nome do arquivo. */
    public String process(FileUpload image, ImageSpec spec) {
        try {
            Files.createDirectories(spec.directory());
            String fileName = UUID.randomUUID()
                    .toString()
                    .replace("-", "") + ".jpg";

            Path target = spec.directory().resolve(fileName);

            Thumbnails.of(image.filePath().toFile())
                    .useExifOrientation(true)
                    .crop(Positions.CENTER)
                    .size(spec.outputSize(), spec.outputSize())
                    .addFilter(ImageProcessingService::flattenOnWhite)
                    .outputFormat("jpg")
                    .outputQuality(QUALITY)
                    .toFile(target.toFile());

            return fileName;

        } catch (IOException ex) {
            throw new ImageProcessingException("Falha ao salvar a imagem.", ex);
        }
    }

    public List<String> validate(FileUpload image) {
        return validate(image, ImageSpec.PRODUCT);
    }

    public List<String> validate(FileUpload image, ImageSpec spec) {
        var errors = new ArrayList<String>();

        if (image == null || image.size() == 0) {
            errors.add("A imagem é obrigatória.");
            return errors;
        }

        if (image.size() > spec.maxBytes()) {
            errors.add("A imagem excede o limite de " + spec.maxBytes() / (1024 * 1024) + " MB.");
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

                if (!spec.formats().isEmpty()
                        && !spec.formats().contains(reader.getFormatName().toLowerCase(Locale.ROOT))) {
                    errors.add("Use uma imagem JPEG ou PNG.");
                    return errors;
                }

                int w = reader.getWidth(0);
                int h = reader.getHeight(0);

                if (Math.min(w, h) < spec.minShortSide()) {
                    errors.add("Resolução mínima de " + spec.minShortSide() + "px no menor lado.");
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
        return resolve(fileName, ImageSpec.PRODUCT);
    }

    public Path resolve(String fileName, ImageSpec spec) {
        var base = spec.directory().toAbsolutePath().normalize();
        var path = base.resolve(fileName).normalize();
        if (!path.startsWith(base)) {
            throw new NotFoundException("Imagem não encontrada.");
        }
        return path;
    }

    /** Remove um arquivo substituído. Uma falha aqui não impede a operação principal. */
    public void delete(String fileName, ImageSpec spec) {
        if (fileName == null) return;

        try {
            Files.deleteIfExists(resolve(fileName, spec));
        } catch (IOException ex) {
            LOG.warnf(ex, "Não foi possível remover a imagem %s", fileName);
        }
    }

    /** O JPEG não tem transparência: áreas transparentes de um PNG ficam brancas. */
    private static BufferedImage flattenOnWhite(BufferedImage source) {
        if (!source.getColorModel().hasAlpha()) return source;

        var flattened = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
        var graphics = flattened.createGraphics();
        graphics.drawImage(source, 0, 0, Color.WHITE, null);
        graphics.dispose();

        return flattened;
    }
}
