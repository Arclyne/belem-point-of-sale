package mx.uv.fei.belempointofsale.presentation;


public interface OverlayDialog extends KeyboardTarget {

    default boolean shouldKeepBackgroundFocus() {
        return false;
    }
}
