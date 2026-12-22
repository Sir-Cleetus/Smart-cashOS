package cash.sample.controls;

import cash.sample.builders.AlertBuilder;
import cash.sample.controls.abstracts.BaseControl;
import cash.sample.data.AppContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;

public class MainMenuController extends BaseControl {
    @FXML
    Button adminButton;

    @FXML
    Button adminStockAlert;

    @FXML
    public void initialize() {
        if(adminButton != null && adminStockAlert != null) {
            setupMainMenu();
        }
    }

    public MainMenuController(AppContext providedContext) {
        super(providedContext);
    }

    public void setupMainMenu() {
        boolean isUserAdmin = this.appContext.getCurrentUser().isAdmin();
        adminButton.setVisible(isUserAdmin);

        // Temporary value until alerts are calculated. -Stu
        boolean stockThresholdWarn = true;

        adminStockAlert.setVisible(stockThresholdWarn && isUserAdmin);
    }

    public void startSales() { //used to put the user into the sales screen
        try {
            this.appContext.getNavigator().openWindow("/cash/sample/Item_Sales.fxml", 620, 640,
                    "Hello");
        } catch (IllegalStateException | NullPointerException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void getAdminMenu(ActionEvent e) { //used to load the getAdminMenu menu
        try {
            this.appContext.getNavigator().openWindow(e, "/cash/sample/AdminPage.fxml", 620,
                    640, "Admin Menu");
        } catch (NullPointerException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void Logout(ActionEvent e) { //lets the user logout
        try{
            this.appContext.getNavigator().closeScene(e);
        } catch (IllegalStateException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }
}
