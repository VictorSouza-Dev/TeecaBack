package model.bo.seed;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.bo.ImageProcessingService;
import model.dao.CategoryDAO;
import model.dao.ProductDAO;
import model.dao.UserDAO;
import model.entity.CategoryEntity;
import model.entity.ProductEntity;
import model.entity.UserEntity;
import model.entity.enums.UserRole;
import model.security.cryptography.BCryptEncrypter;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Popula o banco com categorias, produtos e um usuário de teste ao iniciar a aplicação.
 *
 * - Só executa quando {@code teca.seed.enabled=true}, que é ativado apenas no perfil
 *   de desenvolvimento ({@code %dev}) em application.properties. Em produção fica desligado.
 * - É idempotente: categorias são identificadas pelo nome, produtos pelo SKU (único) e o
 *   usuário de teste pelo e-mail, portanto reiniciar a aplicação não duplica registros.
 * - A senha do usuário de teste é gravada com o mesmo hash BCrypt usado no cadastro.
 * - As imagens ficam em src/main/resources/seed/products e são copiadas para o diretório
 *   de armazenamento de imagens dos produtos somente se ainda não existirem.
 */
@ApplicationScoped
public class DevDataSeeder {

    private static final Logger LOG = Logger.getLogger(DevDataSeeder.class);
    private static final String IMAGE_RESOURCE_DIR = "seed/products/";

    @ConfigProperty(name = "teca.seed.enabled", defaultValue = "false")
    boolean seedEnabled;

    @Inject CategoryDAO categoryDAO;
    @Inject ProductDAO productDAO;
    @Inject ImageProcessingService imageProcessingService;
    @Inject UserDAO userDAO;
    @Inject BCryptEncrypter encrypter;

    record UserSeed(String name, String email, String password) {}

    static final UserSeed TEST_USER = new UserSeed("teste", "teste@gmail.com", "123456");

    record CategorySeed(String name) {}

    record ProductSeed(
            String sku,
            String category,
            String name,
            String description,
            String longDescription,
            double price,
            int quantity,
            String size,
            String itemCondition,
            String storageLocation,
            String image
    ) {}

    static final List<CategorySeed> CATEGORIES = List.of(
            new CategorySeed("Quadros e Ilustrações"),
            new CategorySeed("Fotografias"),
            new CategorySeed("Objetos de Cena")
    );

    static final List<ProductSeed> PRODUCTS = List.of(
            // Quadros e Ilustrações
            new ProductSeed("SEED-QUA-001", "Quadros e Ilustrações",
                    "Ilustração “OK!” em Nanquim",
                    "Ilustração original em nanquim azul sobre papel creme.",
                    "Traço solto e bem-humorado em nanquim azul, com moldura de madeira clara. "
                            + "Ideal para escritórios criativos, estúdios e cenários com pegada retrô.",
                    45.0, 3, "50 x 50 cm", "Excelente", "Galpão A - Prateleira 1",
                    "ilustracao-ok-nanquim.jpg"),
            new ProductSeed("SEED-QUA-002", "Quadros e Ilustrações",
                    "Ilustração Teclado — Detalhe",
                    "Recorte ampliado da série em nanquim, com foco nas teclas.",
                    "Composição gráfica de linhas grossas em azul profundo. Funciona muito bem "
                            + "em dupla com a ilustração “OK!” ou sozinha em paredes menores.",
                    38.0, 2, "40 x 40 cm", "Excelente", "Galpão A - Prateleira 1",
                    "ilustracao-teclado-detalhe.jpg"),
            new ProductSeed("SEED-QUA-003", "Quadros e Ilustrações",
                    "Ilustração Balão “OK”",
                    "Peça minimalista com o balão de fala da série em nanquim.",
                    "Ilustração de traço único e fundo creme, com moldura fina preta. "
                            + "Traz leveza e humor para ambientes de trabalho e recepções.",
                    32.0, 4, "30 x 30 cm", "Muito bom", "Galpão A - Prateleira 2",
                    "ilustracao-balao-ok.jpg"),

            // Fotografias
            new ProductSeed("SEED-FOT-001", "Fotografias",
                    "Fotografia “Estrada de Verão”",
                    "Registro de viagem a bordo de um carro clássico amarelo.",
                    "Impressão fine art em papel algodão, com moldura de madeira natural. "
                            + "As cores quentes e o toldo listrado evocam memórias de viagens de verão.",
                    55.0, 2, "60 x 60 cm", "Excelente", "Galpão B - Gaveta 3",
                    "fotografia-estrada-de-verao.jpg"),
            new ProductSeed("SEED-FOT-002", "Fotografias",
                    "Fotografia “Painel Vintage”",
                    "Detalhe do volante e do painel de um carro clássico.",
                    "Fotografia documental com tons terrosos e textura de filme. "
                            + "Indicada para ambientes com decoração vintage e cenografia de época.",
                    48.0, 1, "50 x 50 cm", "Muito bom", "Galpão B - Gaveta 3",
                    "fotografia-painel-vintage.jpg"),
            new ProductSeed("SEED-FOT-003", "Fotografias",
                    "Fotografia “Toldo Listrado”",
                    "Composição colorida com o toldo listrado laranja e branco.",
                    "Fotografia de forte apelo gráfico, com listras diagonais e cores vibrantes. "
                            + "Temporariamente indisponível: todas as unidades estão locadas.",
                    42.0, 0, "50 x 50 cm", "Bom", "Galpão B - Gaveta 4",
                    "fotografia-toldo-listrado.jpg"),

            // Objetos de Cena
            new ProductSeed("SEED-OBJ-001", "Objetos de Cena",
                    "Conjunto Mesa Posta Rústica",
                    "Kit completo para mesa posta em estilo rústico.",
                    "Inclui caminho de mesa de linho cru, sousplats de fibra natural, pratos de "
                            + "cerâmica off-white e guardanapos verde-oliva. Perfeito para eventos e ensaios.",
                    120.0, 2, "Para 4 pessoas", "Excelente", "Galpão C - Estante 1",
                    "objeto-mesa-posta-rustica.jpg"),
            new ProductSeed("SEED-OBJ-002", "Objetos de Cena",
                    "Fruteira de Cerâmica Off-White",
                    "Fruteira artesanal de cerâmica com acabamento acetinado.",
                    "Peça funda e de bordas suaves, ótima para compor mesas, aparadores e "
                            + "produções fotográficas de gastronomia.",
                    28.0, 5, "30 cm de diâmetro", "Muito bom", "Galpão C - Estante 2",
                    "objeto-fruteira-ceramica.jpg"),
            new ProductSeed("SEED-OBJ-003", "Objetos de Cena",
                    "Arranjo de Crisântemos Bordô",
                    "Arranjo de flores permanentes em tom bordô com vaso de vidro.",
                    "Flores permanentes de toque realista, que não murcham durante o evento. "
                            + "Dá um ponto de cor marcante a mesas, aparadores e vitrines.",
                    35.0, 3, "35 cm de altura", "Excelente", "Galpão C - Estante 2",
                    "objeto-arranjo-crisantemos.jpg")
    );

    @Transactional
    void onStart(@Observes StartupEvent event) {
        if (!seedEnabled) return;

        Map<String, CategoryEntity> categories = new HashMap<>();
        int createdCategories = 0;

        for (var seed : CATEGORIES) {
            var existing = categoryDAO.findByName(seed.name());
            if (existing.isPresent()) {
                categories.put(seed.name(), existing.get());
            } else {
                var category = new CategoryEntity(seed.name());
                categoryDAO.save(category);
                categories.put(seed.name(), category);
                createdCategories++;
            }
        }

        int createdProducts = 0;

        for (var seed : PRODUCTS) {
            if (productDAO.existsBySku(seed.sku())) continue;

            var product = new ProductEntity();
            product.setSku(seed.sku());
            product.setName(seed.name());
            product.setDescription(seed.description());
            product.setLongDescription(seed.longDescription());
            product.setPrice(seed.price());
            product.setQuantity(seed.quantity());
            product.setSize(seed.size());
            product.setItemCondition(seed.itemCondition());
            product.setStorageLocation(seed.storageLocation());
            product.setFileName(copyImage(seed.image()));
            product.setMimeType("image/jpeg");
            product.getCategories().add(categories.get(seed.category()));

            productDAO.save(product);
            createdProducts++;
        }

        boolean createdUser = seedTestUser();

        LOG.infof("Seed de desenvolvimento: %d categoria(s), %d produto(s) e %d usuário(s) inseridos.",
                createdCategories, createdProducts, createdUser ? 1 : 0);
    }

    private boolean seedTestUser() {
        if (userDAO.getByEmail(TEST_USER.email()) != null) return false;

        var user = new UserEntity();
        user.setName(TEST_USER.name());
        user.setEmail(TEST_USER.email());
        user.setPassword(encrypter.hashPassword(TEST_USER.password()));
        user.setRole(UserRole.USER);

        userDAO.save(user);
        return true;
    }

    private String copyImage(String fileName) {
        var target = imageProcessingService.resolve(fileName);

        if (Files.isRegularFile(target)) return fileName;

        try (InputStream in = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream(IMAGE_RESOURCE_DIR + fileName)) {

            if (in == null) {
                LOG.warnf("Imagem de seed não encontrada: %s", fileName);
                return null;
            }

            Files.createDirectories(target.getParent());
            Files.copy(in, target);
            return fileName;
        } catch (IOException ex) {
            LOG.warnf(ex, "Não foi possível copiar a imagem de seed %s", fileName);
            return null;
        }
    }
}
