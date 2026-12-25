package cash.sample.controls;

import cash.sample.builders.AlertBuilder;
import cash.sample.controls.abstracts.BaseControl;
import cash.sample.data.AppContext;
import javafx.event.ActionEvent;

import javafx.scene.control.Alert;
import java.io.IOException;

public class AdminMenuController extends BaseControl {
    public AdminMenuController(AppContext providedContext) {
        super(providedContext);
    }

    public void createSettingsMenu(ActionEvent e)  {
        try {
            this.appContext.getNavigator().closeScene(e);
        } catch (IllegalStateException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        try{
            this.appContext.getNavigator().openWindow("/cash/sample/Admin_Settings.fxml", 620, 640,
                    "Creation Item");
        } catch (IllegalStateException | NullPointerException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void createItemMenu(ActionEvent event) {
        try {
            this.appContext.getNavigator().closeScene(event);
        } catch(IllegalStateException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        try {
            this.appContext.getNavigator().openWindow("/cash/sample/Create_Item.fxml", 620, 640,
                    "Creation Item");
        } catch (IllegalStateException | NullPointerException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void createStockMenu(ActionEvent event) throws IOException {
        try {
            this.appContext.getNavigator().closeScene(event);
        } catch(IllegalStateException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        try {
            this.appContext.getNavigator().openWindow("/cash/sample/Stock_Item.fxml", 620, 640,
                    "Creation Item");
        } catch (IllegalStateException | NullPointerException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void deleteItemMenu() {
        try {
            this.appContext.getNavigator().openWindow("/cash/sample/Admin_DeleteItem.fxml", 620, 640,
                    "Delete Item");
        } catch (IllegalStateException | NullPointerException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void createAccount(ActionEvent w) {
        try {
            this.appContext.getNavigator().closeScene(w);
        } catch(IllegalStateException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        try {
            this.appContext.getNavigator().openWindow("/cash/sample/Create_Account.fxml", 620, 640,
                    "Account Creation!");
        } catch (IllegalStateException | NullPointerException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void backToUserMenu(ActionEvent e) {
        try {
            this.appContext.getNavigator().openWindow("/cash/sample/Main_Menu.fxml", 620, 640,
                    "Admin Menu");

            this.appContext.getNavigator().closeScene(e);
        } catch (IllegalStateException | NullPointerException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }
}
