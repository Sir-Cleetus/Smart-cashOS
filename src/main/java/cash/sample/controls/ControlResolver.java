package cash.sample.controls;

import javafx.fxml.FXMLLoader;

import javax.sql.DataSource;

public final class ControlResolver {
    public static void resolveControl(FXMLLoader loader, DataSource source) {
        loader.setControllerFactory(classType -> {
            if (classType == Controls.class) {
                return new Controls(source);
            }

            if(classType == AdminControls.class) {
                return new AdminControls(source);
            }

            throw new IllegalArgumentException("Unknown control.");
        });
    }
}
