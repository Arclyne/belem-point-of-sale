package mx.uv.fei.belempointofsale.presentation;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.util.Callback;


public final class ViewLoader {

    private static final String LOAD_FAILED_MESSAGE = "Could not load the view ";

    private final Callback<Class<?>, Object> controllerFactory;

    public ViewLoader(Callback<Class<?>, Object> controllerFactory) {
        this.controllerFactory = controllerFactory;
    }

    public <T> LoadedView<T> load(String viewName) throws ViewLoadException {
        LoadedView<T> loadedView;
        try {
            FXMLLoader loader = new FXMLLoader(ViewLoader.class.getResource(viewName));
            loader.setControllerFactory(controllerFactory);
            Parent root = loader.load();
            loadedView = new LoadedView<>(root, loader.getController());
        } catch (IOException e) {
            throw new ViewLoadException(LOAD_FAILED_MESSAGE + viewName, e);
        }
        return loadedView;
    }
}
