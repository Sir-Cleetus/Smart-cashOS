package cash.sample.controls;

import cash.sample.builders.AlertBuilder;
import cash.sample.controls.abstracts.BaseControl;
import cash.sample.data.AppContext;
import cash.sample.utils.HoursWorkedCalculator;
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
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Objects;

public class ItemSalesController extends BaseControl {
    ArrayList<String> items = new ArrayList<>();
    ArrayList<BigDecimal> price = new ArrayList<>();

    @FXML
    private TextField itemAdd;

    @FXML
    private Text itemSaleError;

    public ItemSalesController(AppContext providedContext) {
        super(providedContext);
    }

    public void itemSales() {
        String Current_Item;
        Current_Item = itemAdd.getText().toLowerCase();
        final String sql = "SELECT * FROM items ";

        try (Connection connection = this.appContext.getAppContextDataSource().getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery(sql);

            while (resultSet.next()) {
                String dataItem = Objects.requireNonNull(resultSet.getString("name"),
                        "Name cannot be null.");

                Objects.requireNonNull(resultSet.getString("price"), "Price cannot be null.");

                double dataPrice = Double.parseDouble(resultSet.getString("price"));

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
                "Update items SET sales_amount= sales_amount + 1";

        try(Connection connection = this.appContext.getAppContextDataSource().getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(updateSql);

            for (int i = 0; i < items.size(); i++) {
                currentItem = items.get(i);

                // Commented because of the modified update string. -Stu
                //preparedStatement.setString(1, CurrentItem);
                preparedStatement.executeUpdate();
                saleWorth = saleWorth.add(price.get(i));
            }

            this.appContext.getCurrentUser().recordEarning(saleWorth);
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

        final String sql = "INSERT into Sales (id,name,date,time) " +
                "VALUES (?,?,?,?)";

        try(Connection connection = this.appContext.getAppContextDataSource().getConnection()) {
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

    public void endSales(ActionEvent w) { //used to end the sale and modify the users stats
        //updates the user info
        final String SQL = "UPDATE user SET revenue=?, millis_worked=? WHERE name=?";

        try(Connection connection = this.appContext.getAppContextDataSource().getConnection()) {
            this.appContext.getCurrentUser().recordHoursWorked(HoursWorkedCalculator.calculate(this.appContext.getStartShift(), System.currentTimeMillis()));

            PreparedStatement statement = connection.prepareStatement(SQL);
            statement.setBigDecimal(1, this.appContext.getCurrentUser().getGrossEarning());
            statement.setLong(2, this.appContext.getCurrentUser().getHoursWorked());
            statement.setString(3, this.appContext.getCurrentUser().getName());

            statement.executeUpdate();
            connection.close();

            this.appContext.getNavigator().closeScene(w);
        } catch (SQLException | IllegalArgumentException | IllegalStateException | ArithmeticException e) {
            AlertBuilder alertBuilder = new AlertBuilder();
            alertBuilder.setAlertContentText(e.getMessage());

            Alert newAlert = alertBuilder.createAlert();
            newAlert.showAndWait();
        }
    }
}
