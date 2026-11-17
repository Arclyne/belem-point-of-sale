package mx.uv.fei.belempointofsale.presentation.control;

import java.util.Optional;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;


public final class PhotoView extends StackPane {

    private static final String STYLE_CLASS = "photo";
    private static final String EMPTY_STYLE_CLASS = "photo-empty";
    private static final String PLACEHOLDER_STYLE_CLASS = "photo-placeholder";
    private static final String ACCESSIBLE_TEXT_WITH_PHOTO = "Foto del producto";
    private static final String ACCESSIBLE_TEXT_WITHOUT_PHOTO = "Sin foto";
    private static final double DEFAULT_SIZE = 44;
    private static final double PLACEHOLDER_RATIO = 0.45;
    private static final double CORNER_DIAMETER = 12;

    private final ImageView imageView = new ImageView();
    private final IconView placeholderIconView = new IconView();
    private final Rectangle roundedClip = new Rectangle();
    private double size;

    public PhotoView() {
        placeholderIconView.setIcon(Icon.IMAGE);
        placeholderIconView.getStyleClass().add(PLACEHOLDER_STYLE_CLASS);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        roundedClip.setArcWidth(CORNER_DIAMETER);
        roundedClip.setArcHeight(CORNER_DIAMETER);
        setClip(roundedClip);
        getChildren().addAll(placeholderIconView, imageView);
        getStyleClass().add(STYLE_CLASS);
        setSize(DEFAULT_SIZE);
        show(Optional.empty());
    }

    public static PhotoView of(Optional<Image> image, double size) {
        PhotoView photoView = new PhotoView();
        photoView.setSize(size);
        photoView.show(image);
        return photoView;
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
        imageView.setFitWidth(size);
        imageView.setFitHeight(size);
        roundedClip.setWidth(size);
        roundedClip.setHeight(size);
        placeholderIconView.setSize(Math.round(size * PLACEHOLDER_RATIO));
    }

    public void show(Optional<Image> image) {
        imageView.setImage(image.orElse(null));
        imageView.setVisible(image.isPresent());
        placeholderIconView.setVisible(image.isEmpty());
        getStyleClass().remove(EMPTY_STYLE_CLASS);
        if (image.isEmpty()) {
            getStyleClass().add(EMPTY_STYLE_CLASS);
        }
        setAccessibleText(image.isPresent() ? ACCESSIBLE_TEXT_WITH_PHOTO : ACCESSIBLE_TEXT_WITHOUT_PHOTO);
    }
}
