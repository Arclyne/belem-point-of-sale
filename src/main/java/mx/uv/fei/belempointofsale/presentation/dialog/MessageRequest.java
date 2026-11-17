package mx.uv.fei.belempointofsale.presentation.dialog;

import java.util.List;

import javafx.scene.Node;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public record MessageRequest(String title, Icon icon, List<Node> body, boolean shouldCloseOnTyping) {

    public MessageRequest {
        body = List.copyOf(body);
    }
}
