package cash.sample.controls;

import cash.sample.builders.AlertBuilder;
import cash.sample.builders.UserBuilder;
import cash.sample.builders.enums.UserType;
import cash.sample.controls.abstracts.BaseControl;

import cash.sample.data.AppContext;
import cash.sample.utils.HoursWorkedCalculator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import java.math.BigDecimal;
import java.time.LocalDate;

import java.time.LocalTime;
import java.sql.*;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;

import java.util.Objects;

public class Controls extends BaseControl {
    ArrayList<String> items = new ArrayList<>(); //global tbd
    ArrayList<BigDecimal> price = new ArrayList<>(); //global tbd
    ArrayList<String> itemAlert = new ArrayList<>();

    @FXML
    private TextField saleValue;

    @FXML
    Text itemRestrictedItem;

    @FXML
    private Label userHours;

    @FXML
    private Text userRevenue;

    public Controls(AppContext appContext) {
        super(appContext);
    }

    public void submitSales() { //this is used when a user sumbits a sale in here to make it repitible
        try {
            double sale = Double.parseDouble(saleValue.getText());
            this.appContext.getCurrentUser().recordEarning(BigDecimal.valueOf(sale));
        } catch (NullPointerException | IllegalArgumentException | ArithmeticException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        System.out.println(this.appContext.getCurrentUser().getGrossEarning());
        System.out.println(this.appContext.getCurrentUser().getName());
    }

    public void employeeStart() { //this is the start of the gui for the staff menu
        try {
            this.appContext.getNavigator().openWindow("/cash/sample/Staff_Menu.fxml", 620, 640,
                    "Hello");
        } catch(IllegalStateException | NullPointerException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void adminStart() { //this is the start of the gui and login menu
        try {
            this.appContext.getNavigator().openWindow("/cash/sample/Admin_Main_Menu.fxml", 620, 640,
                    "Hello");

            /* I've removed the reference to the checkQuantityAlert.
             * I cannot find a reference to the value named quantity in the database.
             * I also can't find the associated other columns (Quantity_Alert).
             * As such, I've removed the reference to the function.
             * Partly because I'm not sure as what the correct structure should be.
             * Or if there's an unreleased database version that's been worked on which isn't in release.
             *                              -Stu
             */

            //checkQuantityAlert();
        } catch (IllegalStateException | NullPointerException /*| SQLException*/ e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void checkQuantityAlert() throws SQLException {
        //checks to see if the quanity is good
        
        try(Connection connection = this.appContext.getAppContextDataSource().getConnection()) {
            String get_Items = "SELECT * FROM items WHERE quantity < quanitity_alert";
            String Get_Alert = "";

            PreparedStatement preparedStatement = connection.prepareStatement(get_Items);
            // PreparedStatement get_Alert = connection.prepareStatement(Get_Alert);
            //
            // preparedStatement.executeUpdate();

            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                String item_Name = resultSet.getString("Name");
                int Quanity = resultSet.getInt("Quantity");
                int alert_Amount = resultSet.getInt("Quanitity_Alert");

                System.out.println("Item: " + item_Name + " is low");
            }

            resultSet.close();
            preparedStatement.close();
        }
    }

    public void createItemRestrictedPage() { //this is in case a item is age resitricted it creates the menu speretly so it can be closed if they are over the limit
        try {
            this.appContext.getNavigator().openWindow("/cash/sample/RestrictedItem.fxml", 620, 640,
                    "Restricted Item");
        } catch (IllegalStateException | NullPointerException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void itemRestrictionNO(ActionEvent event) throws InterruptedException {
        itemRestrictedItem.setText("Sale Canceled Will Be Returning you to the Sales page Shortly Thank You");

        items.clear();
        price.clear();

        Thread.sleep(3000);

        try {
            this.appContext.getNavigator().closeScene(event);
        } catch(IllegalStateException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void itemRestrictionYes(ActionEvent event) { //if the customer is over the age limit it will close the age restricton Page
        try {
            this.appContext.getNavigator().closeScene(event);
        } catch(IllegalStateException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void selfViewSubmit() { //allows the user to view their own account doesnt use the databse as we have their stats in current user
        try {
            this.appContext.getNavigator().openWindow("Self_View_account.fxml", 620, 640,
                    "View Account");
        } catch (IllegalStateException | NullPointerException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void updateSelf() { //used to update the self view screen due to the way labels are loaded this is needed
        userHours.setText(Long.toString(this.appContext.getCurrentUser().getHoursWorked()));
        userRevenue.setText((this.appContext.getCurrentUser().getGrossEarning().toString()));
    }
}