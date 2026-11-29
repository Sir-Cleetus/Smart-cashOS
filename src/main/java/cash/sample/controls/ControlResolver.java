package cash.sample.controls;

import cash.sample.Admin_Controls;
import cash.sample.Controls;
import javafx.fxml.FXMLLoader;

import javax.sql.DataSource;

public final class ControlResolver {
    public static void resolveControl(FXMLLoader loader, DataSource source) {
        loader.setControllerFactory(classType -> {
            if (classType == Controls.class) {
                return new Controls(source);
            }

            if(classType == Admin_Controls.class) {
                return new Admin_Controls(source);
            }

            throw new IllegalArgumentException("Unknown control.");
        });
    }
}
