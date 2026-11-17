package mx.uv.fei.belempointofsale.presentation.icon;

import javafx.scene.layout.Region;
import javafx.scene.shape.SVGPath;
import javafx.scene.transform.Scale;


public final class IconView extends Region {

    private static final double VIEW_BOX_SIZE = 24;
    private static final String STYLE_CLASS = "icon-view";
    private static final String SHAPE_STYLE_CLASS = "icon-shape";

    private final SVGPath shape = new SVGPath();
    private final Scale shapeScale = new Scale();
    private Icon icon;
    private double size;

    public IconView() {
        shape.setManaged(false);
        shape.getStyleClass().add(SHAPE_STYLE_CLASS);
        shape.getTransforms().add(shapeScale);
        getChildren().add(shape);
        getStyleClass().add(STYLE_CLASS);
        setSize(VIEW_BOX_SIZE);
    }

    public Icon getIcon() {
        return icon;
    }

    public void setIcon(Icon icon) {
        this.icon = icon;
        shape.setContent(icon.pathData());
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
        shapeScale.setX(size / VIEW_BOX_SIZE);
        shapeScale.setY(size / VIEW_BOX_SIZE);
    }
}
