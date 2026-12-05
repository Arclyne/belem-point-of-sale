package mx.uv.fei.belempointofsale.presentation;

import java.util.Locale;
import java.util.Optional;

import javafx.scene.input.KeyCode;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public enum Section {
    CHECKOUT("Cobrar", KeyCode.F1, Icon.CART),
    PRODUCTS("Productos", KeyCode.F2, Icon.BOX),
    CREDIT("Fiado", KeyCode.F3, Icon.USERS),
    CASH("Caja", KeyCode.F4, Icon.REGISTER),
    REPORTS("Reportes", KeyCode.F5, Icon.CHART);

    private static final String VIEW_NAME_PATTERN = "%1$s/%1$s-section.fxml";

    private final String title;
    private final KeyCode shortcut;
    private final Icon icon;

    Section(String title, KeyCode shortcut, Icon icon) {
        this.title = title;
        this.shortcut = shortcut;
        this.icon = icon;
    }

    public static Optional<Section> ofShortcut(KeyCode keyCode) {
        Optional<Section> matchingSection = Optional.empty();
        for (Section candidate : values()) {
            if (candidate.shortcut == keyCode) {
                matchingSection = Optional.of(candidate);
            }
        }
        return matchingSection;
    }

    public String title() {
        return title;
    }

    public KeyCode shortcut() {
        return shortcut;
    }

    public Icon icon() {
        return icon;
    }

    public String viewName() {
        return String.format(VIEW_NAME_PATTERN, name().toLowerCase(Locale.ROOT));
    }
}
