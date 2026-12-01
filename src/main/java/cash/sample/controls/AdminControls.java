package cash.sample.controls;

import cash.sample.Main;
import cash.sample.User;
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
import java.util.Objects;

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

    public AdminControls(DataSource source) {
        super(source);
    }

    public void createAccount(ActionEvent w) {
        Stage Current = (Stage) ((Node) w.getSource()).getScene().getWindow(); //for getting the main menu stage

        try {
            Current.close(); //closes the main menu stage
        } catch(IllegalStateException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.getCreatedAlert();
            newAlert.showAndWait();
        }

        Stage Stage_Account_Creation = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("createAccount.fxml"));
        ControlResolver.resolveControl(fxmlLoader, dataSource);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Stage_Account_Creation.setTitle("Account Creation!");
            Stage_Account_Creation.setScene(scene);
            Stage_Account_Creation.show();
        } catch (IOException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.getCreatedAlert();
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
                Back2Menu(w);
            }
        } catch (SQLException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.getCreatedAlert();
            newAlert.showAndWait();
        }
    }

    public void createItem() { //used to create items in the item table
        final String insert = "INSERT INTO items  (Name, Price, Restricted)" + //inserts the new item into the databse
                "VALUES (?, ?, ?)";

        String itemName = createItemItemName.getText();

        BigDecimal itemPrice = new BigDecimal(createItemItemPrice.getText());
        BigDecimal itemPriceRounder;

        try(Connection connection = dataSource.getConnection()) {
            itemPriceRounder = itemPrice.setScale(1, RoundingMode.FLOOR);
            Double price = itemPriceRounder.doubleValue();// this is used to round

            System.out.println(itemPriceRounder);
            System.out.println(price);

            int restricted = createItemRestricted.isSelected() ? 1 : 0;

            PreparedStatement preparedStatement = connection.prepareStatement(insert);

            preparedStatement.setString(1, itemName);
            preparedStatement.setDouble(2, price);
            preparedStatement.setInt(3, restricted);

            preparedStatement.executeUpdate();
            preparedStatement.close();

            createItemError.setText("Item Created");
        } catch (SQLException | ArithmeticException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.getCreatedAlert();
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
                    deleteItemError.setText("Deleted Item");
                    break;
                case 1:
                    deleteItemError.setText("Item not Found");
                    break;
                default:
                    deleteItemError.setText("There was an unexcpected Item");
            }
        } catch(SQLException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.getCreatedAlert();
            newAlert.showAndWait();
        }
    }

    public void viewAccount() {
        Stage Stage_Admin_Login = new Stage();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("View_Account.fxml"));
        ControlResolver.resolveControl(fxmlLoader, dataSource);

        try {
            Scene scene = new Scene(fxmlLoader.load(), 620, 640);
            Stage_Admin_Login.setTitle("Hello!");
            Stage_Admin_Login.setScene(scene);
            Stage_Admin_Login.show();
        } catch (IOException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.getCreatedAlert();
            newAlert.showAndWait();
        }
    }

    public void Submit_View() { //submits the user request to view
        User user = new User("");
        
        final String sql = "SELECT * FROM user";

        String name = enterName.getText();

        try(Connection connection = dataSource.getConnection()) {
            // Stage User_Login = (Stage) ((Node) w.getSource()).getScene().getWindow();

            Statement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery(sql);

            while (resultSet.next()) {
                user.setName(resultSet.getString("name"));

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

            Alert newAlert = alertBuilder.getCreatedAlert();
            newAlert.showAndWait();
        }
    }

    @FXML
    TextField Stock_ItemQuanity;
    @FXML
    TextField Stock_ItemName;
    @FXML
    Text Stock_ItemError;

    public void Stock_Item_Submit() { //this is the Handling function for submiting Stocking of an Item
        try {
            String Item_Name = Stock_ItemName.getText().toLowerCase();
            int Stock_Quantity = Integer.parseInt(Stock_ItemQuanity.getText());

            Connection connection = DriverManager.getConnection(
                    "jdbc:mysql://127.0.0.1:3306/test",
                    "root",
                    "1234"
            );
            String Sql = "Update items SET Quantity = Quantity + ? WHERE Name=?";

            PreparedStatement preparedStatement = connection.prepareStatement(Sql);

            System.out.println(Stock_Quantity);

            preparedStatement.setInt(1, Stock_Quantity);
            preparedStatement.setString(2, Item_Name);

            Stock_ItemError.setText("Item Stocked");

            preparedStatement.executeUpdate();

            preparedStatement.close();


        } catch (NumberFormatException e) { //for checking if the user enterd anything but a number
            Stock_ItemError.setText("You did not enter a Number Please Enter a Number");
        } catch (SQLDataException sqlDataException) {
            System.out.println("Item Not Found");
        } catch (SQLException e) {
            System.out.println("Error with connecting with server");
        }


    }

    @FXML
    TextField Alert_Name;
    @FXML
    TextField Alert_Quanity;
    @FXML
    Text Admin_SettingsError;

    public void Alert_Qaunity_Submit() throws SQLException { //creates the alert for the user in the item schema

        Connection connection = DriverManager.getConnection(
                "jdbc:mysql://127.0.0.1:3306/test",
                "root",
                "1234"
        );

        try {
            String ItemAmount = StockAlert_ItemAmmount.getText().toLowerCase();
            int itemamount2 = Integer.parseInt(ItemAmount);
//            String sql = "INSERT into alertitems (Name,AlertValue) " +
//                    "VALUES (?,?)";

            String sql = "UPDATE items SET Quanitity_Alert = ? WHERE Name=?";

            PreparedStatement preparedStatement = connection.prepareStatement(sql);

            preparedStatement.setString(1, StockAlert_ItemName.getText());
            preparedStatement.setInt(2, itemamount2);


            int affectedRows = preparedStatement.executeUpdate();
            preparedStatement.close();
            if (affectedRows > 0) {
                Stock_ItemError.setText("Stock alert Added");
            } else {
                Stock_ItemError.setText("Item already exsists");
            }
        } catch (NumberFormatException e) {
            Stock_ItemError.setText("Pleas enter a number");
        }


    }


    @FXML
    Text StockAlert_Error;
    @FXML
    TextField StockAlert_ItemName;
    @FXML
    TextField StockAlert_ItemAmmount;

    public void StockAlert_Submit() throws SQLException {
        String ItemName = StockAlert_ItemName.getText().toLowerCase();
        String ItemAmount = StockAlert_ItemAmmount.getText().toLowerCase();
        int itemamount2 = Integer.parseInt(ItemAmount);

        Connection connection = DriverManager.getConnection(
                "jdbc:mysql://127.0.0.1:3306/test",
                "root",
                "1234"
        );


//tbd add check to see if item exsists


        try {
//            String sql = "INSERT into alertitems (Name,AlertValue) " +
//                    "VALUES (?,?)";

            String sql = "UPDATE items SET Quanitity_Alert = ? WHERE Name=?";

            PreparedStatement preparedStatement = connection.prepareStatement(sql);

            preparedStatement.setString(2, StockAlert_ItemName.getText().toLowerCase());
            preparedStatement.setInt(1, itemamount2);


            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                Stock_ItemError.setText("Stock alert Added");
                preparedStatement.close();
                connection.close();

            } else {
                Stock_ItemError.setText("Item Not found");
                preparedStatement.close();
                connection.close();

            }
        } catch (NumberFormatException e) {
            Stock_ItemError.setText("Pleas enter a number");
        }


    }

    public void createSettings_Menu(ActionEvent e) throws IOException {

        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow(); //gets the current window to back out

        stage.close();

        Stage CreateItem = new Stage();


        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Admin_Settings.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 620, 640);
        CreateItem.setTitle("Creation Item");
        CreateItem.setScene(scene);
        CreateItem.show();

    }

    public void create_QuanityAlert(ActionEvent e) throws IOException {
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow(); //gets the current window to back out

        stage.close();

        Stage CreateItem = new Stage();


        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Admin_StockAlert.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 620, 640);
        CreateItem.setTitle("Creation Item");
        CreateItem.setScene(scene);
        CreateItem.show();

    }

    public void CreateItem_Menu(ActionEvent event) throws IOException {

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); //gets the current window to back out

        stage.close();

        Stage CreateItem = new Stage();


        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("createItem.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 620, 640);
        CreateItem.setTitle("Creation Item");
        CreateItem.setScene(scene);
        CreateItem.show();


    }


    public void DeleteItemMenu() throws IOException {
        Stage Stage_Admin_Menu = new Stage();


        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Admin_DeleteITem.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 620, 640);
        Stage_Admin_Menu.setTitle("Delete Item");
        Stage_Admin_Menu.setScene(scene);
        Stage_Admin_Menu.show();
    }


    public void CreateStock_Menu(ActionEvent event) throws IOException {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); //gets the current window to back out

        stage.close();

        Stage CreateItem = new Stage();


        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Stock_Item.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 620, 640);
        CreateItem.setTitle("Creation Item");
        CreateItem.setScene(scene);
        CreateItem.show();

    }

    public void Backout(ActionEvent e) throws IOException { // this loads back to the login screen tbd refactor name

        Main main = new Main();


        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow(); //gets the current window to back out

        stage.close();


        Stage Main_Menu = new Stage();

        main.start(Main_Menu);
    }


    public void Back2Menu(ActionEvent e) throws IOException { //returns the user back to menu tbd refactor name

        Stage Stage_Admin_Menu = new Stage();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("AdminPage.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 620, 640);
        Stage_Admin_Menu.setTitle("Admin Menu");
        Stage_Admin_Menu.setScene(scene);
        Stage_Admin_Menu.show();

        Stage Current = (Stage) ((Node) e.getSource()).getScene().getWindow();
        Current.close();
    }

    public void backtoUserMenu(ActionEvent e) throws IOException {
        Stage Stage_Admin_Menu = new Stage();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Admin_Main_Menu.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 620, 640);
        Stage_Admin_Menu.setTitle("Admin Menu");
        Stage_Admin_Menu.setScene(scene);
        Stage_Admin_Menu.show();

        Stage Current = (Stage) ((Node) e.getSource()).getScene().getWindow();
        Current.close();
    }


    public void Create_SettingsMenu(ActionEvent e) throws IOException {
        Stage Stage_Admin_Menu = new Stage();

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(".fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 620, 640);
        Stage_Admin_Menu.setTitle("Admin Menu");
        Stage_Admin_Menu.setScene(scene);
        Stage_Admin_Menu.show();

        Stage Current = (Stage) ((Node) e.getSource()).getScene().getWindow();
        Current.close();

    }


}
