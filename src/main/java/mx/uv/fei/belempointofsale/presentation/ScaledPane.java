package mx.uv.fei.belempointofsale.presentation;

import javafx.beans.DefaultProperty;
import javafx.scene.layout.Region;
import javafx.scene.transform.Scale;


@DefaultProperty("content")
public final class ScaledPane extends Region {

    private static final double UNSCALED = 1.0;
    private static final double ORIGIN = 0;

    private final Scale contentScale = new Scale();
    private Region content;
    private double scale = UNSCALED;

    public Region getContent() {
        return content;
    }

    public void setContent(Region content) {
        this.content = content;
        content.getTransforms().setAll(contentScale);
        getChildren().setAll(content);
    }

    public double getScale() {
        return scale;
    }

    public void setScale(double scale) {
        this.scale = scale;
        contentScale.setX(scale);
        contentScale.setY(scale);
        requestLayout();
    }

    @Override
    protected void layoutChildren() {
        if (content != null) {
            content.resizeRelocate(ORIGIN, ORIGIN, getWidth() / scale, getHeight() / scale);
        }
    }
}
