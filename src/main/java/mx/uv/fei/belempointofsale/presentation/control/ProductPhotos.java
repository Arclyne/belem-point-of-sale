package mx.uv.fei.belempointofsale.presentation.control;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javafx.scene.image.Image;
import mx.uv.fei.belempointofsale.logic.product.ProductManager;


public final class ProductPhotos {

    private static final double LOADED_SIDE_PIXELS = 384;

    private final ProductManager productManager;
    private final Map<String, Image> loadedImages = new HashMap<>();

    public ProductPhotos(ProductManager productManager) {
        this.productManager = productManager;
    }

    public Optional<Image> find(String imageFile) {
        Optional<Image> image = Optional.empty();
        if (!imageFile.isEmpty()) {
            Image loadedImage = loadedImages.computeIfAbsent(imageFile, this::load);
            image = loadedImage.isError() ? Optional.empty() : Optional.of(loadedImage);
        }
        return image;
    }

    private Image load(String imageFile) {
        String imageUrl = productManager.imagePath(imageFile).toUri().toString();
        return new Image(imageUrl, LOADED_SIDE_PIXELS, LOADED_SIDE_PIXELS, true, true);
    }
}
