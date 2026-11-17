package mx.uv.fei.belempointofsale.presentation.dialog;

import java.util.List;

import javafx.scene.Node;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public record ConfirmRequest(
        String title,
        Icon icon,
        String message,
        List<Node> details,
        ConfirmChoice confirm,
        ConfirmChoice cancel) {

    public ConfirmRequest {
        details = List.copyOf(details);
    }
}
