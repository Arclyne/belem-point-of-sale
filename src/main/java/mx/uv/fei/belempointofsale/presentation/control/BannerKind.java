package mx.uv.fei.belempointofsale.presentation.control;

import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public enum BannerKind {
    OK(Icon.CHECK, "ok"),
    WARNING(Icon.WARNING, "warning"),
    DANGER(Icon.WARNING, "danger"),
    INFO(Icon.INFO, "info");

    private final Icon icon;
    private final String styleClass;

    BannerKind(Icon icon, String styleClass) {
        this.icon = icon;
        this.styleClass = styleClass;
    }

    public Icon icon() {
        return icon;
    }

    public String styleClass() {
        return styleClass;
    }
}
