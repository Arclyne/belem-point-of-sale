package mx.uv.fei.belempointofsale.logic.shortcut;


public enum ShortcutAction {
    OPEN_CHECKOUT(ShortcutScope.EVERYWHERE, "F1"),
    OPEN_PRODUCTS(ShortcutScope.EVERYWHERE, "F2"),
    OPEN_CREDIT(ShortcutScope.EVERYWHERE, "F3"),
    OPEN_CASH(ShortcutScope.EVERYWHERE, "F4"),
    OPEN_REPORTS(ShortcutScope.EVERYWHERE, "F5"),
    CHARGE(ShortcutScope.CHECKOUT, "F12"),
    CANCEL_SALE(ShortcutScope.CHECKOUT, "F8"),
    HOUSE_USE(ShortcutScope.CHECKOUT, "F9"),
    CREATE_SCANNED_PRODUCT(ShortcutScope.CHECKOUT, "F6"),
    NEW_PRODUCT(ShortcutScope.PRODUCTS, "F6"),
    RECEIVE_PURCHASE(ShortcutScope.PRODUCTS, "F7"),
    IMPORT_PRODUCTS(ShortcutScope.PRODUCTS, "F8"),
    ADJUST_STOCK(ShortcutScope.PRODUCTS, "F9"),
    NEW_CUSTOMER(ShortcutScope.CREDIT, "F6"),
    RENAME_CUSTOMER(ShortcutScope.CREDIT, "F7"),
    SHOW_LAST_CREDIT_SALE(ShortcutScope.CREDIT, "F8"),
    WITHDRAW_CASH(ShortcutScope.CASH, "F7"),
    SHOW_CASH_COUNTS(ShortcutScope.CASH, "F8");

    private final ShortcutScope scope;
    private final ShortcutKey defaultKey;

    ShortcutAction(ShortcutScope scope, String defaultKeyName) {
        this.scope = scope;
        this.defaultKey = ShortcutKey.plain(defaultKeyName);
    }

    public ShortcutScope scope() {
        return scope;
    }

    public ShortcutKey defaultKey() {
        return defaultKey;
    }
}
