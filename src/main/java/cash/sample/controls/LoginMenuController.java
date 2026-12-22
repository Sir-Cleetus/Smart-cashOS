package cash.sample.controls;

import cash.sample.builders.AlertBuilder;
import cash.sample.builders.UserBuilder;
import cash.sample.controls.abstracts.BaseControl;
import cash.sample.data.AppContext;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

import javafx.scene.text.Text;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

public class LoginMenuController extends BaseControl {
    //the fxml before are to accesss the boxex in the login  screen
    @FXML
    private TextField userName;

    @FXML
    private TextField password;

    //used to display that the account was not found
    @FXML
    private Text loginTitle;

    public LoginMenuController(AppContext providedContext) {
        super(providedContext);
    }

    public void getMainMenu() {
        try {
            this.appContext.getNavigator().openWindow("/cash/sample/Main_Menu.fxml", 620, 640,
                    "Hello");
        } catch(IllegalStateException | NullPointerException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void loginSubmit(ActionEvent w) {
        //used when the user attempts a login and than handles the login process
        String dataName; //for checking the current database name with the user entered
        String dataPass;

        //used to add the stats to the current user object so that the users stats arnt overidden
        long dataHours;
        BigDecimal dataRevenue;
        String dataRights;

        final String sql = "SELECT * FROM user"; //used to get the database

        try (Connection connection = this.appContext.getAppContextDataSource().getConnection()) {
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery(sql);

            while (resultSet.next()) {
                // getString method can return null on cases (according to its doc)
                // We want to check for this because if this is null its impossible for login checks. - Stu.
                dataName = Objects.requireNonNull(resultSet.getString("name"),
                        "The name result was null.");

                dataPass = Objects.requireNonNull(resultSet.getString("password"),
                        "The password result was null.");

                if (userName.getText().equals(dataName.toLowerCase()) && this.password.getText().equals(dataPass.toLowerCase())) {
                    dataRevenue = resultSet.getBigDecimal("revenue");
                    dataHours = resultSet.getLong("millis_worked");

                    // Checking data rights for the same null problem. - Stu
                    dataRights = Objects.requireNonNull(resultSet.getString("rights"), "Data rights result was null.");

                    this.appContext.setStartShift(System.currentTimeMillis());

                    UserBuilder userBuilder = new UserBuilder();

                    userBuilder.setName(dataName.toLowerCase());
                    userBuilder.setHoursWorked(dataHours);
                    userBuilder.setGrossEarning(dataRevenue);
                    userBuilder.setUserType(dataRights);

                    this.appContext.setCurrentUser(userBuilder.createUser());

                    getMainMenu();
                    this.appContext.getNavigator().closeScene(w);
                } else {
                    loginTitle.setText("Account not Found");
                }
            }
        } catch (SQLException | IllegalStateException | IllegalArgumentException | NullPointerException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    } //when the user begins to login this handles the login
}
