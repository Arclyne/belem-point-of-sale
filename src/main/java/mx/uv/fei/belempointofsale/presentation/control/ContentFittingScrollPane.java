package mx.uv.fei.belempointofsale.presentation.control;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;


public final class ContentFittingScrollPane extends ScrollPane {

    private static final double NO_WIDTH = 0;

    public ContentFittingScrollPane(Node content) {
        super(content);
    }

    @Override
    public Orientation getContentBias() {
        return Orientation.HORIZONTAL;
    }

    @Override
    protected double computePrefHeight(double width) {
        double prefHeight = super.computePrefHeight(width);
        Node content = getContent();
        if (width > NO_WIDTH && content != null) {
            double contentWidth = width - snappedLeftInset() - snappedRightInset();
            prefHeight = content.prefHeight(contentWidth) + snappedTopInset() + snappedBottomInset();
        }
        return prefHeight;
    }
}
