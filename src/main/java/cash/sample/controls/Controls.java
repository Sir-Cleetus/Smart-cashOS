package cash.sample.controls;

import cash.sample.builders.User;
import cash.sample.builders.AlertBuilder;
import cash.sample.builders.UserBuilder;
import cash.sample.builders.enums.UserType;
import cash.sample.controls.abstracts.BaseControl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.io.IOException;

import java.sql.*;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Controls extends BaseControl {
    public long startShift; //gets the user current starting time as of shift for u8se

    ArrayList<String> items = new ArrayList<>(); //global tbd
    ArrayList<BigDecimal> price = new ArrayList<>(); //global tbd
    ArrayList<String> itemAlert = new ArrayList<>();

    //the fxml before are to accesss the boxex in the login  screen
    @FXML
    private TextField userName;

    @FXML
    private TextField password;

    //used to display that the account was not found
    @FXML
    private Text loginTitle;

    @FXML
    private TextField itemAdd;

    @FXML
    private Text itemSaleError;

    @FXML
    private TextField saleValue;

    @FXML
    Button adminStockAlert;

    @FXML
    Text itemRestrictedItem;

    @FXML
    private Label userHours;

    @FXML
    private Text userRevenue;

    public Controls(DataSource source, User user) {
        super(source, user);
    }

    public void getAdminMenu(ActionEvent e) { //used to load the getAdminMenu menu
        Stage Admin_Menu = (Stage) ((Node) e.getSource()).getScene().getWindow();

        FXMLLoader fxmlLoader = new FXMLLoader(User.class.getResource("/cash/sample/AdminPage.fxml"));
        Scene scene;
        try {
            ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);
            scene = new Scene(fxmlLoader.load(), 620, 640);
            Admin_Menu.setTitle("Admin Menu");
            Admin_Menu.setScene(scene);
            Admin_Menu.show();
        } catch (IOException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void loginSubmit(ActionEvent w) {
        //used when the user attempts a login and than handles the login process
        String dataName; //for checking the current database name with the user entered
        String dataPass;

        //used to add the stats to the current user object so that the users stats arnt overidden
        double dataHours;
        double dataRevenue;
        String dataRights;

        final String sql = "SELECT * FROM user"; //used to get the database

        try (Connection connection = dataSource.getConnection()) {
            Stage User_Login = (Stage) ((Node) w.getSource()).getScene().getWindow();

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
                    dataRevenue = resultSet.getDouble("Revenue");
                    dataHours = resultSet.getDouble("HoursWorked");

                    // Checking data rights for the same null problem. - Stu
                    dataRights = Objects.requireNonNull(resultSet.getString("Rights"), "Data rights result was null.");

                    startShift = System.currentTimeMillis();

                    UserBuilder userBuilder = new UserBuilder();

                    userBuilder.setName(dataName.toLowerCase());
                    userBuilder.setHoursWorked((long) dataHours);
                    userBuilder.setGrossEarning(BigDecimal.valueOf(dataRevenue));
                    userBuilder.setUserType(dataRights);

                    this.currentUser = userBuilder.createUser();

                    if (this.currentUser.getUserType() == UserType.ADMIN) {
                        adminStart();
                        User_Login.close();
                    } else {
                        employeeStart();
                        User_Login.close();
                    }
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

    public void startSales() { //used to put the user into the sales screen
        Stage Sales_Tracker = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(User.class.getResource("/cash/sample/Item_Sales.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Sales_Tracker.setTitle("Hello");
            Sales_Tracker.setScene(scene);
            Sales_Tracker.show();
        } catch (IOException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void itemSales() {
        String Current_Item;
        Current_Item = itemAdd.getText().toLowerCase();
        final String sql = "SELECT * FROM items ";

        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery(sql);

            while (resultSet.next()) {
                String dataItem = Objects.requireNonNull(resultSet.getString("Name"),
                        "Name cannot be null.");

                Objects.requireNonNull(resultSet.getString("price"), "Price cannot be null.");

                double dataPrice = Double.parseDouble(resultSet.getString("Price"));

                // Can't find the table in the database, so I omitted it. - Stu
                //int Restricted = resultSet.getInt("Restricted");

                if (Current_Item.equalsIgnoreCase(dataItem)) {
                    // Omitted due to the omitted Restricted value. - Stu
                    /*if (Restricted == 1) {
                      *  createItemRestrictedPage();
                    }*/

                    items.add(dataItem);
                    price.add(BigDecimal.valueOf(dataPrice));
                    itemSaleError.setText("Added Item");
                    return;
                }
            }
            itemSaleError.setText("The Item has not been found");
            // NOTE: IOException should be placed within the catch if Restricted table is added to database. - Stu
        } catch (SQLException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void itemSaleEnd() {
        String currentItem;
        BigDecimal saleWorth = new BigDecimal("0");

        /* The statement originally included: Quantity = Quantity - 1 WHERE Name=?
         * However, there isn't anything called quantity in the database I grabbed.
         * So it's been omitted for now. -Stu
         */
        final String updateSql =
                "Update items SET Sales_Ammount= Sales_Ammount + 1";

        try(Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(updateSql);

            for (int i = 0; i < items.size(); i++) {
                currentItem = items.get(i);

                // Commented because of the modified update string. -Stu
                //preparedStatement.setString(1, CurrentItem);
                preparedStatement.executeUpdate();
                saleWorth = saleWorth.add(price.get(i));
            }

            this.currentUser.recordEarning(saleWorth);
            itemSaleError.setText("Sale Succeeded.");
            saleTracker();
        } catch (SQLException | IllegalArgumentException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void saleTracker()  { //used to get the date of the sales and add them to the sales database
        //used to create a date format and get the dates only  used here so no need for global
        DateTimeFormatter Time = DateTimeFormatter.ofPattern("HH:mm:ss");
        DateTimeFormatter date = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        final String sql = "INSERT into Sales (idSales,Name,Date,Time) " +
                "VALUES (?,?,?,?)";

        try(Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);

            for (String item : items) {
                /* The database configuration suggests an id should be provided when a sale goes through.
                 * However, there is no assigned value for an ID in the original insert, nor an autoincrement.
                 * Given that it's using an INT for an id, I'm simply running a random number implementation.
                 * It will collide at some point with pre-existing records.
                 * However, I don't want to change the general structure of the database without review.
                 * This fork is simply just hitting any bugs and clearing out the GitHub issues. -Stu
                 */
                preparedStatement.setString(1, String.valueOf((int)(Math.random() * 1001)));
                preparedStatement.setString(2, item);
                preparedStatement.setString(3, String.format(LocalDate.now().format(date)));
                preparedStatement.setString(4, String.format(LocalTime.now().format(Time)));

                preparedStatement.executeUpdate();
                preparedStatement.close();
            }   
        } catch(SQLException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void submitSales() { //this is used when a user sumbits a sale in here to make it repitible
        System.out.println(this.currentUser.getGrossEarning());

        try {
            double sale = Double.parseDouble(saleValue.getText());
            this.currentUser.recordEarning(BigDecimal.valueOf(sale));
        } catch (NullPointerException | IllegalArgumentException | ArithmeticException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        System.out.println(this.currentUser.getGrossEarning());
        System.out.println(this.currentUser.getName());
    }

    public void endSales(ActionEvent w) { //used to end the sale and modify the users stats
        //updates the user info
        final String SQL = "UPDATE user SET Revenue=?, HoursWorked=? WHERE name=?";

        //code below is for storing the users stats into databse
        final long endShift = System.currentTimeMillis();
        long finalTime = endShift - startShift;

        finalTime = finalTime / 1000;
        finalTime = finalTime / 60;
        finalTime = finalTime / 60;
        
        try(Connection connection = dataSource.getConnection()) {
            this.currentUser.recordHoursWorked(finalTime);

            PreparedStatement statement = connection.prepareStatement(SQL);
            statement.setBigDecimal(1, this.currentUser.getGrossEarning());
            statement.setDouble(2, this.currentUser.getHoursWorked());
            statement.setString(3, this.currentUser.getName());

            statement.executeUpdate();

            connection.close();

            Stage Sales = (Stage) ((Node) w.getSource()).getScene().getWindow();

            Sales.close();
        } catch (SQLException | IllegalArgumentException | ArithmeticException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void employeeStart() { //this is the start of the gui for the staff menu
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/Staff_Menu.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Stage Staff_Menu = new Stage();
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Staff_Menu.setTitle("Hello");
            Staff_Menu.setScene(scene);
            Staff_Menu.show();
        } catch(IllegalStateException | IOException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void adminStart() { //this is the start of the gui and login menu
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/Admin_Main_Menu.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Stage Staff_Menu = new Stage();
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);

            Staff_Menu.setTitle("Hello");
            Staff_Menu.setScene(scene);
            Staff_Menu.show();

            /* I've removed the reference to the checkQuantityAlert.
             * I cannot find a reference to the value named quantity in the database.
             * I also can't find the associated other columns (Quantity_Alert).
             * As such, I've removed the reference to the function.
             * Partly because I'm not sure as what the correct structure should be.
             * Or if there's an unreleased database version that's been worked on which isn't in release.
             *                              -Stu
             */

            //checkQuantityAlert();
        } catch (IllegalStateException | IOException /*| SQLException*/ e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void checkQuantityAlert() throws SQLException {
        //checks to see if the quanity is good
        
        try(Connection connection = dataSource.getConnection()) {
            String get_Items = "SELECT * FROM items WHERE Quantity < Quanitity_Alert";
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
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/RestrictedItem.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Stage Staff_Menu = new Stage();
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Staff_Menu.setTitle("Restricted Item");
            Staff_Menu.setScene(scene);
            Staff_Menu.show();
        } catch (IllegalStateException | IOException e) {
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

        Stage Main_Menu = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Main_Menu.close();
    }

    public void itemRestrictionYes(ActionEvent event) { //if the customer is over the age limit it will close the age restricton Page
        Stage Main_Menu = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Main_Menu.close();
    }

    public void Logout(ActionEvent e) { //lets the user logout
        Stage Main_Menu = (Stage) ((Node) e.getSource()).getScene().getWindow();

        try{
            Main_Menu.close();
        } catch (IllegalStateException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void selfViewSubmit() { //allows the user to view their own account doesnt use the databse as we have their stats in current user
        FXMLLoader fxmlLoader = new FXMLLoader(User.class.getResource("Self_View_account.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);
        Scene scene;

        try {
            Stage Self_view = new Stage();
            scene = new Scene(fxmlLoader.load(), 620, 640);
            Self_view.setTitle("View Account");
            Self_view.setScene(scene);
            Self_view.show();
        } catch (IllegalStateException | IOException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void updateSelf() { //used to update the self view screen due to the way labels are loaded this is needed
        userHours.setText(Long.toString(this.currentUser.getHoursWorked()));
        userRevenue.setText((this.currentUser.getGrossEarning().toString()));
    }
}