package mx.uv.fei.belempointofsale.logic.shortcut;


public final class ShortcutTakenException extends Exception {

    private static final String MESSAGE = "The key is already used by ";

    private final transient ShortcutAction holder;

    public ShortcutTakenException(ShortcutAction holder) {
        super(MESSAGE + holder);
        this.holder = holder;
    }

    public ShortcutAction holder() {
        return holder;
    }
}
