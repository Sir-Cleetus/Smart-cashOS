package cash.sample.utils;

import cash.sample.data.AppContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

public record SceneNavigator(AppContext appContext) {
    private Parent loadView(String fxPath) {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxPath));

        fxmlLoader.setControllerFactory(classType -> {
            try {
                return classType.getConstructor(AppContext.class).newInstance(this.appContext);
            } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException("Unable to initialise controller: " + e);
            }
        });

        try {
            return fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException("Unable to load view: " + e);
        }
    }

    public void openWindow(String fxPath, int width, int height, String title) {
        Parent parent = this.loadView(fxPath);
        Stage newStage = new Stage();
        Scene newScene = new Scene(parent, width, height);

        newStage.setTitle(title);
        newStage.setScene(newScene);
        newStage.show();
    }

    public void openWindow(ActionEvent e, String fxPath, int width, int height, String title) {
        Parent parent = this.loadView(fxPath);
        Stage newStage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        Scene newScene = new Scene(parent, width, height);

        newStage.setTitle(title);
        newStage.setScene(newScene);
        newStage.show();
    }

    public void closeScene(ActionEvent event) {
        Stage newStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        newStage.close();
    }
}
