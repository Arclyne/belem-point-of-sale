package mx.uv.fei.belempointofsale.presentation;

import java.util.Locale;
import java.util.Optional;

import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutAction;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutScope;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public enum Section {
    CHECKOUT("Cobrar", ShortcutAction.OPEN_CHECKOUT, Icon.CART),
    PRODUCTS("Productos", ShortcutAction.OPEN_PRODUCTS, Icon.BOX),
    CREDIT("Fiado", ShortcutAction.OPEN_CREDIT, Icon.USERS),
    CASH("Caja", ShortcutAction.OPEN_CASH, Icon.WALLET),
    REPORTS("Reportes", ShortcutAction.OPEN_REPORTS, Icon.CHART);

    private static final String VIEW_NAME_PATTERN = "%1$s/%1$s-section.fxml";

    private final String title;
    private final ShortcutAction openAction;
    private final Icon icon;

    Section(String title, ShortcutAction openAction, Icon icon) {
        this.title = title;
        this.openAction = openAction;
        this.icon = icon;
    }

    public static Optional<Section> openedBy(ShortcutAction action) {
        Optional<Section> matchingSection = Optional.empty();
        for (Section candidate : values()) {
            if (candidate.openAction == action) {
                matchingSection = Optional.of(candidate);
            }
        }
        return matchingSection;
    }

    public String title() {
        return title;
    }

    public ShortcutAction openAction() {
        return openAction;
    }

    public ShortcutScope shortcutScope() {
        ShortcutScope scope = ShortcutScope.EVERYWHERE;
        for (ShortcutScope candidate : ShortcutScope.values()) {
            if (candidate.name().equals(name())) {
                scope = candidate;
            }
        }
        return scope;
    }

    public Icon icon() {
        return icon;
    }

    public String viewName() {
        return String.format(VIEW_NAME_PATTERN, name().toLowerCase(Locale.ROOT));
    }
}
