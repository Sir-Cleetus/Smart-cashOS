package cash.sample;


import cash.sample.builders.AlertBuilder;
import cash.sample.config.DatabaseConfig;
import cash.sample.config.DatabaseLoader;
import cash.sample.controls.ControlResolver;
import cash.sample.data.AppContext;
import cash.sample.factories.MySqlDataSourceFactory;
import cash.sample.builders.User;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;

import javax.sql.DataSource;
import java.io.IOException;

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
        //DatabaseConfig config = DatabaseLoader.loadEnvironment();
        //DataSource dataSource = MySqlDataSourceFactory.createDataSource(config);

        AppContext appContext = new AppContext();
        appContext.setAppContextDataSource(MySqlDataSourceFactory.createDataSource(DatabaseLoader.loadEnvironment()));

        //this is the start of the gui and login menu
        FXMLLoader fxmlLoader = new FXMLLoader(User.class.getResource("/cash/sample/Staff_Login.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource);
        Scene scene;
        try {
            Stage Login = new Stage();
            scene = new Scene(fxmlLoader.load(), 620, 640);
            Login.setTitle("Staff Login");
            Login.setScene(scene);
            Login.show();
        } catch (IllegalStateException | IOException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
        //the actuall login and checker for account is in the controller class for the sake of keeping current track of the User account
    }
}