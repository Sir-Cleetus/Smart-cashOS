package cash.sample.controls;

import cash.sample.Main;
import cash.sample.builders.User;
import cash.sample.builders.AlertBuilder;
import cash.sample.controls.abstracts.BaseControl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import javax.sql.DataSource;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;

public class AdminControls extends BaseControl {
    //the below get a text field to get user input from the Create Account GUI
    @FXML
    private TextField enterName;

    @FXML
    private Text createAccountTitle;

    @FXML
    private TextField password;

    @FXML
    private CheckBox adminCheck;

    @FXML
    private TextField passCheck;

    @FXML
    TextField createItemItemName;

    @FXML
    TextField createItemItemPrice;

    @FXML
    Text createItemError;

    @FXML
    CheckBox createItemRestricted;

    @FXML
    TextField deleteItemText;

    @FXML
    Text deleteItemError;

    @FXML
    TextField stockItemQuantity;

    @FXML
    TextField stockItemName;

    @FXML
    Text stockItemError;

    @FXML
    TextField alertName;

    @FXML
    TextField alertQuantity;

    @FXML
    Text adminSettingsError;

    @FXML
    Text stockAlertError;

    @FXML
    TextField stockAlertItemName;

    @FXML
    TextField stockAlertItemAmount;

    public AdminControls(DataSource source, User user) {
        super(source, user);
    }

    public void createAccount(ActionEvent w) {
        Stage Current = (Stage) ((Node) w.getSource()).getScene().getWindow(); //for getting the main menu stage

        try {
            Current.close(); //closes the main menu stage
        } catch(IllegalStateException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        Stage Stage_Account_Creation = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/Create_Account.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Stage_Account_Creation.setTitle("Account Creation!");
            Stage_Account_Creation.setScene(scene);
            Stage_Account_Creation.show();
        } catch (IOException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void submitCreate(ActionEvent w) throws IOException { //creates new account
        //        User.createAccount(Enter_Name.getText());

        try(Connection connection = dataSource.getConnection()) {
            String password = this.password.getText();
            String userRights = "Staff";

            if (adminCheck.isSelected()) { //used to check if the password was entered multiple times
                userRights = "Admin";
            }

            if (!this.passCheck.getText().equals(password)) {
                createAccountTitle.setText("Password Is incorrect");
            } else {
                final String insert = "INSERT INTO USER  (name, password, Rights)" + //inserts the new account into the databse
                        "VALUES (?, ?, ?)";

                PreparedStatement preparedStatement = connection.prepareStatement(insert);
                preparedStatement.setString(1, enterName.getText().toLowerCase());
                preparedStatement.setString(2, password.toLowerCase());
                preparedStatement.setString(3, userRights);

                preparedStatement.executeUpdate();
                preparedStatement.close();
                backToMenu(w);
            }
        } catch (SQLException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void createItem() { //used to create items in the item table
        // Restricted has been removed from the insert, the table doesn't contain it in the downloadable version.
        final String insert = "INSERT INTO items  (Name, Price)" + //inserts the new item into the databse
                "VALUES (?, ?)";

        String itemName = createItemItemName.getText();

        try(Connection connection = dataSource.getConnection()) {
            BigDecimal itemPrice = new BigDecimal(createItemItemPrice.getText());
            BigDecimal itemPriceRounder;

            itemPriceRounder = itemPrice.setScale(1, RoundingMode.FLOOR);
            Double price = itemPriceRounder.doubleValue();// this is used to round

            int restricted = createItemRestricted.isSelected() ? 1 : 0;

            PreparedStatement preparedStatement = connection.prepareStatement(insert);

            preparedStatement.setString(1, itemName);
            preparedStatement.setDouble(2, price);
            //preparedStatement.setInt(3, restricted);

            preparedStatement.executeUpdate();
            preparedStatement.close();

            createItemError.setText("Item Created");
        } catch (SQLException | ArithmeticException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        } catch (NumberFormatException e) {
            createItemError.setText("Please enter a Number");
        }
    }

    public void deleteItem() { //deletes an Item
        final String sql = "DELETE FROM items WHERE Name =  ?";

        try(Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);

            preparedStatement.setString(1, deleteItemText.getText().toLowerCase());
            int affectedRows = preparedStatement.executeUpdate();

            switch (affectedRows) {
                case 0:
                    deleteItemError.setText("Deleted Item.");
                    break;
                case 1:
                    deleteItemError.setText("Item not Found.");
                    break;
                default:
                    deleteItemError.setText("There was an unexpected item.");
            }
        } catch(SQLException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void viewAccount() {
        Stage Stage_Admin_Login = new Stage();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/View_Account.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Stage_Admin_Login.setTitle("Hello!");
            Stage_Admin_Login.setScene(scene);
            Stage_Admin_Login.show();
        } catch (IOException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    /*public void submitView() { //submits the user request to view
        // User user = new User("");

        final String sql = "SELECT * FROM user";

        String name = enterName.getText();

        try(Connection connection = dataSource.getConnection()) {
            // Stage User_Login = (Stage) ((Node) w.getSource()).getScene().getWindow();

            Statement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery(sql);

            while (resultSet.next()) {
                // user.setName(resultSet.getString("name"));

                if (name.equals(user.getName())) {
                    //tbd add in view account screen
                    break;
                } else {
                    System.out.println("Account not found");
                    //tbd put in account
                }
            }
        } catch (SQLException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }*/

    public void stockItemSubmit() { //this is the Handling function for submiting Stocking of an Item
        String Item_Name = stockItemName.getText().toLowerCase();
        final String Sql = "Update items SET Quantity = Quantity + ? WHERE Name=?";

        try(Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(Sql);

            int Stock_Quantity = Integer.parseInt(stockItemQuantity.getText());

            preparedStatement.setInt(1, Stock_Quantity);
            preparedStatement.setString(2, Item_Name);

            stockItemError.setText("Item Stocked");

            // Removed the execution of the update as quantity does not exist within the table. -Stu
            // preparedStatement.executeUpdate();
            preparedStatement.close();
        } catch (NumberFormatException e) { //for checking if the user enterd anything but a number
            stockItemError.setText("You did not enter a Number Please Enter a Number");
        } catch (SQLDataException sqlDataException) {
            System.out.println("Item Not Found");
        } catch (SQLException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void alertQuantitySubmit() { //creates the alert for the user in the item schema
        String itemAmount = stockAlertItemAmount.getText().toLowerCase();

        final String sql = "UPDATE items SET Quanitity_Alert = ? WHERE Name=?";

        try(Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);

            int itemAmountTwo = Integer.parseInt(itemAmount);

            /*String sql = "INSERT into alertitems (Name,AlertValue) " +
                    "VALUES (?,?)";*/

            preparedStatement.setString(1, stockAlertItemName.getText());
            preparedStatement.setInt(2, itemAmountTwo);

            int affectedRows = preparedStatement.executeUpdate();

            preparedStatement.close();

            if (affectedRows > 0) {
                stockItemError.setText("Stock alert added.");
            } else {
                stockItemError.setText("Item already exists.");
            }
        } catch (NumberFormatException e) {
            stockItemError.setText("Pleas enter a number");
        } catch (SQLException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void stockAlertSubmit() {
        String itemName = stockAlertItemName.getText().toLowerCase();
        String ItemAmount = stockAlertItemAmount.getText().toLowerCase();
        final String sql = "UPDATE items SET Quanitity_Alert = ? WHERE Name=?";

        try(Connection connection = dataSource.getConnection()){
            PreparedStatement preparedStatement = connection.prepareStatement(sql);

            int itemAmountTwo = Integer.parseInt(ItemAmount);

            //tbd add check to see if item exsists

            /*String sql = "INSERT into alertitems (Name,AlertValue) " +
                    "VALUES (?,?)";*/

            preparedStatement.setString(2, stockAlertItemName.getText().toLowerCase());
            preparedStatement.setInt(1, itemAmountTwo);

            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows > 0) {
                stockItemError.setText("Stock alert Added");

            } else {
                stockItemError.setText("Item Not found");
            }

            preparedStatement.close();
        } catch (SQLException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        } catch (NumberFormatException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText("The number provided was not valid.");

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void createSettingsMenu(ActionEvent e)  {
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow(); //gets the current window to back out

        try {
            stage.close();
        } catch (IllegalStateException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        Stage CreateItem = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/Admin_Settings.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try{
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            CreateItem.setTitle("Creation Item");
            CreateItem.setScene(scene);
            CreateItem.show();
        } catch (IOException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void createQuantityAlert(ActionEvent e) throws IOException {
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow(); //gets the current window to back out

        try {
            stage.close();
        } catch (IllegalStateException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        Stage CreateItem = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/Admin_StockAlert.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            CreateItem.setTitle("Creation Item");
            CreateItem.setScene(scene);
            CreateItem.show();
        } catch (IOException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void createItemMenu(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); //gets the current window to back out

        try {
            stage.close();
        } catch(IllegalStateException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        Stage CreateItem = new Stage();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/Create_Item.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            CreateItem.setTitle("Creation Item");
            CreateItem.setScene(scene);
            CreateItem.show();
        } catch (IOException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void deleteItemMenu() {
        Stage Stage_Admin_Menu = new Stage();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/Admin_DeleteITem.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Stage_Admin_Menu.setTitle("Delete Item");
            Stage_Admin_Menu.setScene(scene);
            Stage_Admin_Menu.show();
        } catch (IOException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void createStockMenu(ActionEvent event) throws IOException {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); //gets the current window to back out

        try {
            stage.close();
        } catch(IllegalStateException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }

        Stage CreateItem = new Stage();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/Stock_Item.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            CreateItem.setTitle("Creation Item");
            CreateItem.setScene(scene);
            CreateItem.show();
        } catch (IOException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void backout(ActionEvent e) { // this loads back to the login screen tbd refactor name
        Main main = new Main();
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow(); //gets the current window to back out

        try {
            stage.close();
            Stage Main_Menu = new Stage();
            main.start(Main_Menu);
        } catch (IllegalStateException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void backToMenu(ActionEvent e) { //returns the user back to menu tbd refactor name
        Stage Stage_Admin_Menu = new Stage();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/AdminPage.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Stage_Admin_Menu.setTitle("Admin Menu");
            Stage_Admin_Menu.setScene(scene);
            Stage_Admin_Menu.show();

            Stage Current = (Stage) ((Node) e.getSource()).getScene().getWindow();
            Current.close();
        } catch (IllegalStateException | IOException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void backToUserMenu(ActionEvent e) {
        Stage Stage_Admin_Menu = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/Admin_Main_Menu.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Stage_Admin_Menu.setTitle("Admin Menu");
            Stage_Admin_Menu.setScene(scene);
            Stage_Admin_Menu.show();

            Stage Current = (Stage) ((Node) e.getSource()).getScene().getWindow();
            Current.close();
        } catch (IllegalStateException | IOException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }

    public void createSettingsAdminMenu(ActionEvent e) {
        Stage Stage_Admin_Menu = new Stage();

        // Not sure what an unnamed file resource is doing. -Stu
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/cash/sample/.fxml"));
        ControlResolver.resolveDeps(fxmlLoader, dataSource, this.currentUser);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Stage_Admin_Menu.setTitle("Admin Menu");
            Stage_Admin_Menu.setScene(scene);
            Stage_Admin_Menu.show();

            Stage Current = (Stage) ((Node) e.getSource()).getScene().getWindow();
            Current.close();
        } catch(IllegalStateException | IOException w) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(w.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }
}
