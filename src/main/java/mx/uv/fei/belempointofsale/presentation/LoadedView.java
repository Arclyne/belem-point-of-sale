package mx.uv.fei.belempointofsale.presentation;

import javafx.scene.Parent;


public record LoadedView<T>(Parent root, T controller) {
}
