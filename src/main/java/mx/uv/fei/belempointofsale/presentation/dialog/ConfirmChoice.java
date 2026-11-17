package mx.uv.fei.belempointofsale.presentation.dialog;

import java.util.Set;

import javafx.scene.input.KeyCode;


public record ConfirmChoice(String label, String keycap, Set<KeyCode> keys, String styleClass) {

    public static final String PRIMARY = "primary";
    public static final String DANGER = "danger";
    public static final String HIGHLIGHTED = "highlighted";
    public static final String PLAIN = "plain";

    public ConfirmChoice {
        keys = Set.copyOf(keys);
    }
}
