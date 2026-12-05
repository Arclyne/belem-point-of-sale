package mx.uv.fei.belempointofsale.logic.shortcut;


public enum ShortcutScope {
    EVERYWHERE,
    CHECKOUT,
    PRODUCTS,
    CREDIT,
    CASH;

    public boolean overlaps(ShortcutScope other) {
        return this == EVERYWHERE || other == EVERYWHERE || this == other;
    }
}
