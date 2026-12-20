package cash.sample;


import cash.sample.builders.AlertBuilder;
import cash.sample.config.DatabaseLoader;
import cash.sample.data.AppContext;
import cash.sample.factories.MySqlDataSourceFactory;
import cash.sample.utils.SceneNavigator;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.application.Application;

/**
 * @author Lewis Perry ||| Nickname = Slippy
 * @author Stu (Sir Cleetus)
 * @version 0.43
 *
 *
 */

public class Main extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    public void start(Stage Main_Menu) {
        AppContext appContext = new AppContext(MySqlDataSourceFactory.createDataSource(DatabaseLoader.loadEnvironment()));
        SceneNavigator navigator = new SceneNavigator(appContext);
        appContext.setNavigator(navigator);

        //this is the start of the gui and login menu
        try {
            appContext.getNavigator().openWindow("/cash/sample/Staff_Login.fxml", 620,
                    640, "Staff Login");
        } catch (IllegalStateException | NullPointerException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
        //the actuall login and checker for account is in the controller class for the sake of keeping current track of the User account
    }
}